package pl.rain.autorynek;
import com.google.gson.Gson; import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader; import java.nio.file.Files; import java.nio.file.Path; import java.util.ArrayList; import java.util.List;
public final class MarketConfig {
 private static final Gson GSON=new GsonBuilder().setPrettyPrinting().create();
 private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("rain-autorynek.json");
 public boolean autoBuyEnabled=false, autoSellEnabled=false;
 public double spendingLimit=100000;
 public int clickDelayMs=200, scanIntervalMs=1000, pages=1;
 public List<Entry> entries=new ArrayList<>();
 public static final class Entry { public String itemId; public double maxBuy,sellPrice; public Entry(String id,double buy,double sell){itemId=id;maxBuy=buy;sellPrice=sell;} }
 public static MarketConfig load(){try{if(Files.exists(FILE)){MarketConfig c=GSON.fromJson(Files.readString(FILE),MarketConfig.class);if(c!=null){if(c.entries==null)c.entries=new ArrayList<>();return c;}}}catch(Exception e){System.err.println("[Rain Autorynek] "+e);}return new MarketConfig();}
 public void save(){try{Files.createDirectories(FILE.getParent());Files.writeString(FILE,GSON.toJson(this));}catch(Exception e){System.err.println("[Rain Autorynek] "+e);}}
}