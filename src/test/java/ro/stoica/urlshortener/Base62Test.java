package ro.stoica.urlshortener;

import org.junit.jupiter.api.Test;
import ro.stoica.urlshortener.service.Base62;

import static org.assertj.core.api.Assertions.assertThat;

class Base62Test {

    @Test
    void encodesKnownValues() {
        assertThat(Base62.encode(0)).isEqualTo("0");
        assertThat(Base62.encode(61)).isEqualTo("Z");
        assertThat(Base62.encode(62)).isEqualTo("10");
    }

    @Test
    void roundTrip() {
        for (long v : new long[]{1, 999, 916_132_832L, Long.MAX_VALUE}) {
            assertThat(Base62.decode(Base62.encode(v))).isEqualTo(v);
        }
    }
}
