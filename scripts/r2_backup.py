#!/usr/bin/env python3
"""Store/fetch database backups in the private R2 bucket (standard library only).

  r2_backup.py put <file>         upload to backups/<name> and verify it
  r2_backup.py get <name> <file>  download backups/<name>

Reads R2_* from ENV_FILE. Backups are gzip, NOT encrypted: R2_BACKUP_BUCKET must have
no custom domain and no r2.dev access, and must not be the public image bucket.
"""
import datetime
import hashlib
import hmac
import os
import re
import sys
import urllib.error
import urllib.parse
import urllib.request


def load_env(path):
    env = {}
    with open(path, encoding="utf-8-sig") as f:
        for line in f:
            key, sep, value = line.strip().partition("=")
            if sep and not key.startswith("#"):
                env[key.strip()] = value.strip().strip("\"'")
    return env


def request(env, method, key, body=b""):
    """Signed (AWS SigV4) request for one object."""
    url = "%s/%s/%s" % (env["R2_ENDPOINT"].rstrip("/"), env["R2_BACKUP_BUCKET"], urllib.parse.quote(key))
    parts = urllib.parse.urlsplit(url)
    now = datetime.datetime.now(datetime.timezone.utc).strftime("%Y%m%dT%H%M%SZ")
    digest = hashlib.sha256(body).hexdigest()
    headers = {"host": parts.netloc, "x-amz-content-sha256": digest, "x-amz-date": now}
    signed = ";".join(headers)
    canonical = "\n".join(
        [method, parts.path, "", *("%s:%s" % h for h in headers.items()), "", signed, digest])
    scope = "%s/auto/s3/aws4_request" % now[:8]
    to_sign = "\n".join(
        ["AWS4-HMAC-SHA256", now, scope, hashlib.sha256(canonical.encode()).hexdigest()])
    signing_key = ("AWS4" + env["R2_SECRET_ACCESS_KEY"]).encode()
    for part in scope.split("/"):
        signing_key = hmac.new(signing_key, part.encode(), hashlib.sha256).digest()
    signature = hmac.new(signing_key, to_sign.encode(), hashlib.sha256).hexdigest()
    headers["Authorization"] = "AWS4-HMAC-SHA256 Credential=%s/%s, SignedHeaders=%s, Signature=%s" % (
        env["R2_ACCESS_KEY_ID"], scope, signed, signature)
    if method == "PUT":
        headers["Content-Type"] = "application/gzip"
    req = urllib.request.Request(url, data=body if method == "PUT" else None, method=method, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=60) as resp:
            return resp.read()
    except urllib.error.HTTPError as e:
        code = re.search(r"<Code>(\w+)</Code>", e.read().decode("utf-8", "replace"))
        sys.exit("R2 %s failed: HTTP %d %s" % (method, e.code, code.group(1) if code else ""))
    except OSError as e:
        sys.exit("R2 %s failed: %s" % (method, e))


def main():
    env = load_env(os.environ.get("ENV_FILE", "/home/ubuntu/MuseSkin/.env"))
    names = ("R2_ENDPOINT", "R2_BUCKET", "R2_BACKUP_BUCKET", "R2_ACCESS_KEY_ID", "R2_SECRET_ACCESS_KEY")
    missing = [n for n in names if not env.get(n)]
    if missing:
        sys.exit("Missing in .env: " + ", ".join(missing))
    if env["R2_BACKUP_BUCKET"] == env["R2_BUCKET"]:
        sys.exit("R2_BACKUP_BUCKET must differ from R2_BUCKET: the image bucket is public")

    if len(sys.argv) == 3 and sys.argv[1] == "put":
        with open(sys.argv[2], "rb") as f:
            data = f.read()
        key = "backups/" + os.path.basename(sys.argv[2])
        request(env, "PUT", key, data)
        if request(env, "GET", key) != data:
            sys.exit("R2 copy differs from the local file: " + key)
        print("Uploaded and verified: %s/%s (%d bytes)" % (env["R2_BACKUP_BUCKET"], key, len(data)))
    elif len(sys.argv) == 4 and sys.argv[1] == "get":
        data = request(env, "GET", "backups/" + sys.argv[2])
        with open(sys.argv[3], "wb") as f:
            f.write(data)
    else:
        sys.exit(__doc__)


if __name__ == "__main__":
    main()
