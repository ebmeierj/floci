package io.floci.aws.config;

import io.floci.core.config.LegacyKey;
import io.floci.core.identity.EmulatorIdentity;
import io.floci.core.storage.WalDialect;

import java.nio.file.Path;
import java.util.List;

public final class AwsEmulatorIdentity implements EmulatorIdentity {

    @Override
    public String configPrefix() {
        return "floci";
    }

    @Override
    public Path defaultInitHookRoot() {
        return Path.of("/etc/floci/init");
    }

    @Override
    public List<Path> compatInitHookRoots() {
        return List.of(Path.of("/etc/localstack/init"));
    }

    @Override
    public WalDialect walDialect() {
        return WalDialect.AWS_CBOR;
    }

    @Override
    public List<LegacyKey> legacyKeys() {
        return List.of(
                new LegacyKey("tls.aws-https-port", "tls.https-port"),
                new LegacyKey("docker.api-timeout-seconds", "docker.api-timeout",
                        LegacyKey.Conversion.SECONDS_TO_DURATION));
    }
}
