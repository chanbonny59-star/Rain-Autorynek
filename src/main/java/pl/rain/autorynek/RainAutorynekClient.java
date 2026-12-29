package pl.rain.autorynek;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public final class RainAutorynekClient implements ClientModInitializer {
 private KeyBinding menuKey,addKey;
 private MarketConfig config;
 @Override public void onInitializeClient(){
  config=MarketConfig.load();
  menuKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.rain_autorynek.toggle",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_U,"category.rain_autorynek.general"));
  addKey=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.rain_autorynek.add",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_C,"category.rain_autorynek.general"));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   while(menuKey.wasPressed()){if(client.currentScreen instanceof MarketScreen)client.setScreen(null);else if(client.player!=null)client.setScreen(new MarketScreen(config));}
   while(addKey.wasPressed()){if(client.player!=null)client.setScreen(new AddItemScreen(client.currentScreen,config));}
   MarketBot.tick(client,config);
  });
 }
}