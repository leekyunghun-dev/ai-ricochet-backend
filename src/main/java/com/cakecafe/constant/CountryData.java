package com.cakecafe.constant;

import java.util.Arrays;
import java.util.List;

/**
 * 국가 및 전화번호 코드 공통 데이터 (확장 버전)
 */
public class CountryData {

    public static class Country {
        private final String code;      // ISO 국가 코드
        private final String nameKey;   // 다국어 메시지 키
        private final String dialCode;  // 전화번호 국가 코드

        public Country(String code, String nameKey, String dialCode) {
            this.code = code;
            this.nameKey = nameKey;
            this.dialCode = dialCode;
        }

        public String getCode() { return code; }
        public String getNameKey() { return nameKey; }
        public String getDialCode() { return dialCode; }
    }

    public static final List<Country> COUNTRIES = Arrays.asList(
        new Country("KR", "register.nationality.kr", "+82"),
        new Country("JP", "register.nationality.jp", "+81"),
        new Country("CN", "register.nationality.cn", "+86"),
        new Country("US", "register.nationality.us", "+1"),
        new Country("TW", "register.nationality.tw", "+886"),
        new Country("HK", "register.nationality.hk", "+852"),
        new Country("SG", "register.nationality.sg", "+65"),
        new Country("VN", "register.nationality.vn", "+84"),
        new Country("TH", "register.nationality.th", "+66"),
        new Country("PH", "register.nationality.ph", "+63"),
        new Country("MY", "register.nationality.my", "+60"),
        /*
        new Country("ID", "register.nationality.id", "+62"),
        new Country("AU", "register.nationality.au", "+61"),
        new Country("CA", "register.nationality.ca", "+1"),
        new Country("GB", "register.nationality.gb", "+44"),
        new Country("FR", "register.nationality.fr", "+33"),
        new Country("DE", "register.nationality.de", "+49"),
        new Country("RU", "register.nationality.ru", "+7"),
        new Country("BR", "register.nationality.br", "+55"),
        new Country("IN", "register.nationality.in", "+91"),
        */
        new Country("OTHER", "register.nationality.other", "custom")
    );
}
