package io.github.emberbocor.animalgearstands.platform;

import java.util.ServiceLoader;

public final class Services {
    public static final PlatformHelper PLATFORM = ServiceLoader.load(PlatformHelper.class)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("No Animal Gear Stands platform helper found"));

    private Services() {
    }
}
