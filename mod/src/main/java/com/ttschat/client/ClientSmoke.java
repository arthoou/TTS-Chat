package com.ttschat.client;

import net.minecraft.client.Minecraft;

/**
 * Automated client check (TTSCHAT_SMOKE_CLIENT=1, see tools/client-run.sh): once joined, the client
 * picks a voice, types a chat line and opens the menu, and logs what arrived. Does nothing otherwise.
 */
public final class ClientSmoke {
    public static final boolean ON = System.getenv("TTSCHAT_SMOKE_CLIENT") != null;

    private static volatile boolean speak;
    private static volatile boolean menu;
    private static volatile boolean rendered;
    private static volatile String synth = "none";

    private ClientSmoke() {
    }

    public static void log(String message) {
        if (ON) {
            System.out.println("TTSCHAT CLIENT: " + message);
        }
    }

    public static void speakReceived() {
        speak = true;
    }

    public static void menuRequested() {
        menu = true;
    }

    public static void menuRendered() {
        if (ON && !rendered) {
            rendered = true;
            log("menu rendered");
        }
    }

    public static void synthesized(String what) {
        synth = what;
        log("synth: " + what);
    }

    public static void start() {
        if (!ON) {
            return;
        }
        Thread thread = new Thread(ClientSmoke::run, "ttschat-client-smoke");
        thread.setDaemon(true);
        thread.start();
    }

    /** Joins the server by reflection: the connect screen's signature changes in almost every version. */
    private static void join(Minecraft minecraft, String address) {
        try {
            Class<?> connectScreen = Class.forName("net.minecraft.client.gui.screens.ConnectScreen");
            Class<?> serverAddress = Class.forName("net.minecraft.client.multiplayer.resolver.ServerAddress");
            Class<?> serverData = Class.forName("net.minecraft.client.multiplayer.ServerData");
            Object parsed = serverAddress.getMethod("parseString", String.class).invoke(null, address);
            Object data = null;
            for (java.lang.reflect.Constructor<?> constructor : serverData.getConstructors()) {
                Class<?>[] types = constructor.getParameterTypes();
                if (types.length == 3 && types[0] == String.class && types[1] == String.class) {
                    Object last = types[2] == boolean.class ? Boolean.FALSE
                        : types[2].isEnum() ? Enum.valueOf((Class<Enum>) types[2], "OTHER") : null;
                    data = constructor.newInstance("smoke", address, last);
                    break;
                }
            }
            Object title = Class.forName("net.minecraft.client.gui.screens.TitleScreen").getConstructor().newInstance();
            for (java.lang.reflect.Method method : connectScreen.getMethods()) {
                if (!method.getName().equals("startConnecting")) {
                    continue;
                }
                Class<?>[] types = method.getParameterTypes();
                Object[] args = new Object[types.length];
                for (int i = 0; i < types.length; i++) {
                    Class<?> type = types[i];
                    if (type.isInstance(title)) {
                        args[i] = title;
                    } else if (type == Minecraft.class) {
                        args[i] = minecraft;
                    } else if (type == serverAddress) {
                        args[i] = parsed;
                    } else if (type == serverData) {
                        args[i] = data;
                    } else if (type == boolean.class) {
                        args[i] = Boolean.FALSE;
                    }
                }
                method.invoke(null, args);
                log("connecting to " + address);
                return;
            }
            log("no startConnecting method found");
        } catch (ReflectiveOperationException | RuntimeException e) {
            log("could not connect: " + e);
        }
    }

    private static boolean joined(Minecraft minecraft) {
        return minecraft.player != null && minecraft.getConnection() != null;
    }

    private static void run() {
        Minecraft minecraft = Minecraft.getInstance();
        try {
            String address = "127.0.0.1:" + System.getProperty("ttschat.smoke.port", System.getenv("TTSCHAT_SMOKE_PORT"));
            Thread.sleep(40000L);
            for (int i = 0; i < 240 && !joined(minecraft); i++) {
                if (i % 40 == 0) {
                    minecraft.execute(() -> join(minecraft, address));
                }
                Thread.sleep(500L);
            }
            if (!joined(minecraft)) {
                log("never joined");
            }
            Thread.sleep(8000L);
            log("joined");
            minecraft.execute(() -> ClientCompat.sendCommand("tts speechster portuguese feminine 1"));
            Thread.sleep(3000L);
            minecraft.execute(() -> ClientCompat.sendChat("vc nao ta aqui?"));
            for (int i = 0; i < 60 && "none".equals(synth); i++) {
                Thread.sleep(500L);
            }
            Thread.sleep(2000L);
            minecraft.execute(() -> ClientCompat.sendCommand("tts"));
            for (int i = 0; i < 20 && !rendered; i++) {
                Thread.sleep(500L);
            }
            Thread.sleep(2000L);
        } catch (InterruptedException ignored) {
            return;
        }
        log("SUMMARY speak=" + speak + " menuRequested=" + menu + " menuRendered=" + rendered + " synth=" + synth);
        minecraft.execute(minecraft::stop);
    }
}
