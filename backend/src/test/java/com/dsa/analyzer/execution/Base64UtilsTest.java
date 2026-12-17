package com.dsa.analyzer.execution;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class Base64UtilsTest {

    @Test
    void shouldEncodeAndDecodePlainText() {
        String original = "#include <iostream>\nint main() { return 0; }";
        String encoded = Base64Utils.encode(original);

        assertThat(encoded).isNotBlank();
        assertThat(Base64Utils.decode(encoded)).isEqualTo(original);
    }

    @Test
    void shouldHandleNullGracefully() {
        assertThat(Base64Utils.encode(null)).isNull();
        assertThat(Base64Utils.decode(null)).isNull();
    }
}
