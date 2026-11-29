package com.survey.ai.dto;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Kopyala-yapıştırla gelen baştaki/sondaki boşluk e-postayı geçersiz kılmamalı:
 * önceden "ornek@firma.com " ile giriş @Email doğrulamasına takılıyor ya da
 * kullanıcı bulunamıyordu.
 */
class EmailTrimTest {

    private final ObjectMapper mapper = new ObjectMapper();
    private final Validator validator;

    EmailTrimTest() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            this.validator = factory.getValidator();
        }
    }

    @Test
    void giris_isteginde_bosluklar_kirpilir_ve_dogrulama_gecer() throws Exception {
        LoginRequest request = mapper.readValue(
                "{\"email\":\"  mehmet@ornek.com \",\"password\":\"Demo1234\"}", LoginRequest.class);

        assertThat(request.getEmail()).isEqualTo("mehmet@ornek.com");
        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void kayit_ve_profil_isteklerinde_de_kirpilir() throws Exception {
        assertThat(mapper.readValue("{\"email\":\"a@b.com \"}", UserDto.class).getEmail()).isEqualTo("a@b.com");
        assertThat(mapper.readValue("{\"email\":\" a@b.com\"}", CompanyDto.class).getEmail()).isEqualTo("a@b.com");
        assertThat(mapper.readValue("{\"email\":\"a@b.com\\t\"}", ProfileUpdateRequest.class).getEmail()).isEqualTo("a@b.com");
    }

    @Test
    void bos_e_posta_null_kalmaz_dogrulamaya_takilir() throws Exception {
        LoginRequest request = mapper.readValue("{\"email\":\"   \",\"password\":\"x\"}", LoginRequest.class);
        assertThat(request.getEmail()).isEmpty();
        assertThat(validator.validate(request)).isNotEmpty();
    }
}
