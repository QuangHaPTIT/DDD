package com.custom.OrderService.order.application.utils;

import com.custom.OrderService.order.infrastructure.configuration.exception.ConstrainViolationException;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public final class AddressHelper {
    private static final Pattern SPACES = Pattern.compile(" {2,}");

    public static Pair<String, String> beakIntoStructureName(String fullName) {
        String firstName = null;
        String lastName = null;
        if (StringUtils.isNotBlank(fullName)) {
            fullName = SPACES.matcher(fullName).replaceAll(" ").trim();
            int lastWhiteSpace = fullName.lastIndexOf(" ");
            if (lastWhiteSpace != -1) {
                firstName = fullName.substring(lastWhiteSpace + 1);
                lastName = fullName.substring(0, lastWhiteSpace);
            } else {
                firstName = fullName;
            }
        }
        return Pair.of(firstName, lastName);
    }

    public static AddressAreaModel resolve(AddressRequest request) {
        if (request == null) return new AddressAreaModel();

        Country country = null;
        Province province = null;
        District district = null;
        Ward ward = null;

        var allWards = AddressUtils.wardList();
        ward = getWard(allWards, request);

        var allProvince = AddressUtils.provinceList();
        province = getProvince(allProvince, request, ward);

        var allCountry = AddressUtils.countryList();
        country = getCountry(allCountry, request);

        var allDistrict = AddressUtils.distintList();
        district = getDistrict(allDistrict, request);

        return new AddressAreaModel(country, province, district, ward);
    }

    private static Ward getWard(List<Ward> allWards, AddressRequest request) {
        if (!NumberUtils.isPositive(request.getWardId())
                && StringUtils.isBlank(request.getWardCode())
                && StringUtils.isBlank(request.getWard())) {
            return null;
        }
        Ward ward = null;
        if (NumberUtils.isPositive(request.getWardId())) {
            ward = findFirstById(allWards, w -> Objects.equals(w.getId(), request.getWardId()));
        }
        if (ward == null && StringUtils.isNotBlank(request.getWardCode())) {
            ward = findFirstById(allWards, w -> Objects.equals(w.getCode(), request.getWardCode()));
        }
        if (ward == null && StringUtils.isNotBlank(request.getWard())) {
            ward = findFirstById(allWards, w -> Objects.equals(w.getName(), request.getWard()));
        }

        return ward;
    }

    private static Country getCountry(List<Country> allCountry, AddressRequest request) {
        if (!NumberUtils.isPositive(request.countryId)
                && StringUtils.isBlank(request.getCountryCode())
                && StringUtils.isBlank(request.getCountry())) {
            return null;
        }

        Country country = null;

        if (NumberUtils.isPositive(request.getCountryId())) {
            country = findFirstById(allCountry, c -> Objects.equals(c.id, request.getCountryId()));
        }
        if (country == null && StringUtils.isNotBlank(request.getCountryCode())) {
            country = findFirstById(allCountry, c -> Objects.equals(c.code, request.getCountryCode()));
        }
        if (country == null && StringUtils.isNotBlank(request.getCountry())) {
            country = findFirstById(allCountry, c -> Objects.equals(c.name, request.getCountry()));
        }

        return country;
    }

    private static <T> T findFirstById(List<T> resources, Predicate<T> condition) {
        return resources.stream()
                .filter(condition)
                .findFirst()
                .orElse(null);
    }

    private static String getFullName(String firstName, String lastName) {
        return Stream.of(firstName, lastName)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(" "));
    }

    /*
     * Khi thiết kế phần mềm theo hướng chia module, mỗi module nên làm một việc cụ thể.
     * Để dễ mở rộng và bảo trì, ta nên cô lập module đó —
     * nghĩa là các module khác chỉ nên giao tiếp với nó thông qua đầu vào/đầu ra được xác định rõ ràng,
     * không phụ thuộc vào cách nó hoạt động bên trong.(Kĩ thuật Black box)
     * */


    /*Có nhiệm vụ tìm kiếm và xác thực thông tin tỉnh/ thành phố từ nhiều nguồn khác nhau
     *và đảm bảo tính nhất quán của dữ liệu địa chỉ
     **/
    private static District getDistrict(List<District> allDistrict, AddressRequest request) {
        if (!NumberUtils.isPositive(request.getDistrictId())
                && StringUtils.isBlank(request.getDistrictCode())
                && StringUtils.isBlank(request.getDistrict())) {
            return null;
        }

        District district = null;

        if (!NumberUtils.isPositive(request.getDistrictId())) {
            district = findFirstById(allDistrict, d -> Objects.equals(d.id, request.getDistrictId()));
        }
        if (district == null && StringUtils.isNotBlank(request.getDistrictCode())) {
            district = findFirstById(allDistrict, d -> Objects.equals(d.code, request.getDistrictCode()));
        }
        if (district == null && StringUtils.isNotBlank(request.getDistrict())) {
            district = findFirstById(allDistrict, d -> Objects.equals(d.getName(), request.getDistrict()));
        }

        return district;
    }

    private static Province getProvince(List<Province> allProvince, AddressRequest request, Ward ward) {
        if (!NumberUtils.isPositive(request.getProvinceId())
                && StringUtils.isBlank(request.getProvinceCode())
                && StringUtils.isBlank(request.getProvince())
                && ward.getProvinceId() < 0) {
            return null;
        }

        Province province = null;
        if (NumberUtils.isPositive(request.getProvinceId())) {
            province = findFirstById(allProvince, p -> Objects.equals(p.getId(), request.getProvinceId()));
        }
        if (province == null && StringUtils.isNotBlank(request.getProvinceCode())) {
            province = findFirstById(allProvince, p -> Objects.equals(p.getCode(), request.getProvinceCode()));
        }
        if (province == null && StringUtils.isNotBlank(request.getProvince())) {
            province = findFirstById(allProvince, p -> Objects.equals(p.getName(), request.getProvince()));
        }
        if (NumberUtils.isPositive(ward.getProvinceId())) {
            var provinceCheckedByWard = findFirstById(allProvince, p -> Objects.equals(p.getId(), ward.getProvinceId()));
            if (province == null) {
                province = provinceCheckedByWard;
            } else if (provinceCheckedByWard.getId() != province.id) {
                throw new ConstrainViolationException(
                        "province",
                        "conflict province between ward ward and province");
            }
        }
        return province;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressAreaModel {
        private Country country;
        private Province province;
        private District district;
        private Ward ward;
    }

    @Getter
    @Setter
    @Builder
    public static class Province {
        private int id;
        private String name;
        private String code;
        @JsonProperty("province_id")
        private int provinceId;
    }

    @Getter
    @Setter
    @Builder
    public static class District {
        private int id;
        private String name;
        private String code;
        @JsonProperty("province_id")
        private int provinceId;
    }

    @Getter
    @Setter
    @Builder
    public static class Ward {
        private int id;
        private String name;
        private String code;
        @JsonProperty("district_id")
        private int districtId;
        @JsonProperty("province_id")
        private int provinceId;
    }

    @Getter
    @Setter
    public static class Country {
        private int id;
        private String name;
        private String code;
    }

    @Getter
    @Setter
    @Builder(toBuilder = true)
    public static class AddressRequest {
        private Integer countryId;
        private String countryCode;
        private String country;
        private @Deprecated String countryName;

        private Integer provinceId;
        private String provinceCode;
        private String province;
        private String city;

        private Integer districtId;
        private String districtCode;
        private String district;

        private Integer wardId;
        private String wardCode;
        private String ward;
    }

}
