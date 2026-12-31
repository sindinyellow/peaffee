package com.peaffee.dto.payment;

import jakarta.validation.constraints.Size;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Only a purchase unit's shipping address is a delivery destination. Never use a card's billing address. */
public record ShippingAddress(
        @Size(max = 300) String name,
        @Size(max = 300) String line1,
        @Size(max = 300) String line2,
        @Size(max = 120) String city,
        @Size(max = 300) String region,
        @Size(max = 60) String postalCode,
        @Size(max = 2) String countryCode
) {
    private static final Set<String> ISO_COUNTRIES = Set.of(Locale.getISOCountries());
    public static final Set<String> REGION_REQUIRED = Set.of("US", "CA", "AU", "BR", "CN", "IN", "JP", "MX");
    public static final Set<String> POSTAL_REQUIRED = Set.of(
            "US", "CA", "GB", "AU", "NZ", "BR", "CN", "IN", "JP", "MX", "KR", "TW", "SG", "TH", "PH", "MY",
            "AT", "BE", "BG", "CH", "CY", "CZ", "DE", "DK", "EE", "ES", "FI", "FR", "GR", "HR", "HU", "IT",
            "LT", "LU", "LV", "MT", "NL", "NO", "PL", "PT", "RO", "SE", "SI", "SK", "TR", "ZA");

    public ShippingAddress {
        name = clean(name);
        line1 = clean(line1);
        line2 = clean(line2);
        city = clean(city);
        region = clean(region);
        postalCode = clean(postalCode);
        countryCode = clean(countryCode).toUpperCase(Locale.ROOT);
    }

    public boolean complete() {
        return ISO_COUNTRIES.contains(countryCode) && !name.isBlank() && !line1.isBlank() && !city.isBlank()
                && (!REGION_REQUIRED.contains(countryCode) || !region.isBlank())
                && (!POSTAL_REQUIRED.contains(countryCode) || !postalCode.isBlank());
    }

    public static ShippingAddress fromPaypal(Map<?, ?> shipping) {
        Map<?, ?> address = shipping.get("address") instanceof Map<?, ?> a ? a : Map.of();
        Object fullName = shipping.get("name") instanceof Map<?, ?> n ? n.get("full_name") : null;
        return new ShippingAddress(clean(fullName), clean(address.get("address_line_1")),
                join(clean(address.get("address_line_2")), clean(address.get("address_line_3"))),
                clean(address.get("admin_area_2")), clean(address.get("admin_area_1")),
                clean(address.get("postal_code")), clean(address.get("country_code")));
    }

    public Map<String, Object> toPaypal() {
        var address = new LinkedHashMap<String, String>();
        address.put("country_code", countryCode);
        address.put("address_line_1", line1);
        if (!line2.isBlank()) address.put("address_line_2", line2);
        address.put("admin_area_2", city);
        if (!region.isBlank()) address.put("admin_area_1", region);
        if (!postalCode.isBlank()) address.put("postal_code", postalCode);
        return Map.of("name", Map.of("full_name", name), "address", address);
    }

    public String formatted() {
        return join(line1, line2, city, region, postalCode);
    }

    private static String clean(Object value) {
        return value instanceof String s ? s.strip() : "";
    }

    private static String join(String... parts) {
        return Stream.of(parts).filter(s -> !s.isBlank()).collect(Collectors.joining(", "));
    }
}
