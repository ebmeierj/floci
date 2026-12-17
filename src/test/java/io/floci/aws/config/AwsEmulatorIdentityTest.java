package io.floci.aws.config;

import io.floci.core.config.LegacyKey;
import io.floci.core.config.LegacyKeysInterceptor;
import io.floci.core.storage.WalDialect;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AwsEmulatorIdentityTest {

    private final AwsEmulatorIdentity identity = new AwsEmulatorIdentity();

    @Test
    void identifiesAwsStorageAndHookRoots() {
        assertEquals("floci", identity.configPrefix());
        assertEquals(Path.of("/etc/floci/init"), identity.defaultInitHookRoot());
        assertEquals(Path.of("/etc/localstack/init"), identity.compatInitHookRoots().getFirst());
        assertEquals(WalDialect.AWS_CBOR, identity.walDialect());
    }

    @Test
    void mapsLegacyDockerTimeoutToTheCoreDurationKey() {
        LegacyKey legacyKey = identity.legacyKeys().stream()
                .filter(key -> key.legacy().equals("docker.api-timeout-seconds"))
                .findFirst()
                .orElseThrow();

        assertEquals("docker.api-timeout-seconds", legacyKey.legacy());
        assertEquals("docker.api-timeout", legacyKey.canonical());
        assertEquals("PT5M", legacyKey.conversion().apply("300"));
    }

    @Test
    void legacyTimeoutAndTlsKeysResolveToCoreConfig() {
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultInterceptors()
                .withInterceptors(new LegacyKeysInterceptor())
                .withSources(new PropertiesConfigSource(Map.of(
                        "floci.docker.api-timeout-seconds", "300",
                        "floci.tls.aws-https-port", "4567"), "test", 250))
                .build();

        assertEquals(Duration.ofMinutes(5), config.getValue("floci.docker.api-timeout", Duration.class));
        assertEquals(4567, config.getValue("floci.tls.https-port", Integer.class));
    }
}
