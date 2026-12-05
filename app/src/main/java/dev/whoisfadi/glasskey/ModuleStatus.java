package dev.whoisfadi.glasskey;

/** The module hooks this method inside its own app so the UI can show "active". */
public final class ModuleStatus {
    public static boolean isActive() {
        return Boolean.parseBoolean("false");
    }

    private ModuleStatus() {}
}
