package zqrox.donutirl;

import net.fabricmc.api.ClientModInitializer;

public class DonutIrlClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Rate.init();
    }
}
