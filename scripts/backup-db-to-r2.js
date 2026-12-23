/**
 * Upload a database backup (gzip, NOT encrypted) to a private Cloudflare R2 bucket.
 * R2_BACKUP_BUCKET must not be the public image bucket and must have no public access.
 * Reads credentials from repo-root .env.
 */
import 'dotenv/config';
import fs from 'node:fs';
import path from 'node:path';
import { S3Client, PutObjectCommand } from '@aws-sdk/client-s3';

const { R2_ENDPOINT, R2_BUCKET, R2_BACKUP_BUCKET, R2_ACCESS_KEY_ID, R2_SECRET_ACCESS_KEY } = process.env;

if (!R2_ENDPOINT || !R2_BACKUP_BUCKET || !R2_ACCESS_KEY_ID || !R2_SECRET_ACCESS_KEY) {
  console.error('Missing R2 backup configuration in .env: R2_ENDPOINT / R2_BACKUP_BUCKET / R2_ACCESS_KEY_ID / R2_SECRET_ACCESS_KEY');
  process.exit(1);
}

if (R2_BACKUP_BUCKET === R2_BUCKET) {
  console.error('R2_BACKUP_BUCKET must differ from R2_BUCKET: the image bucket is public');
  process.exit(1);
}

const fileToUpload = process.argv[2];
if (!fileToUpload || !fs.existsSync(fileToUpload)) {
  console.error(`File does not exist: ${fileToUpload}`);
  process.exit(1);
}

const s3 = new S3Client({
  region: 'auto',
  endpoint: R2_ENDPOINT,
  credentials: {
    accessKeyId: R2_ACCESS_KEY_ID,
    secretAccessKey: R2_SECRET_ACCESS_KEY,
  },
});

async function run() {
  const fileName = path.basename(fileToUpload);
  const key = `backups/${fileName}`;
  const fileStream = fs.createReadStream(fileToUpload);

  console.log(`Starting upload: ${fileName} (${(fs.statSync(fileToUpload).size / 1024 / 1024).toFixed(2)} MB) to R2 [${R2_BACKUP_BUCKET}/${key}]...`);

  await s3.send(
    new PutObjectCommand({
      Bucket: R2_BACKUP_BUCKET,
      Key: key,
      Body: fileStream,
      ContentType: 'application/gzip',
    })
  );

  console.log(`✅ Successfully uploaded ${fileName} to Cloudflare R2: ${key}`);
}

run().catch((err) => {
  console.error('❌ Failed to upload backup to R2:', err);
  process.exit(1);
});
