import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.impl.launch.knot.Knot;

public class MixinSmokeTest {
  public static void main(String[] args) throws Exception {
    ClassLoader cl =
        new Knot(EnvType.CLIENT)
            .init(
                new String[] {
                  "--gameDir", Path.of(args[0]).toAbsolutePath().toString(), "--version", "1.21.11"
                });
    String[][] expected = {
      {"class_8711","violet$codec","violet$registered"},
      {"class_634","violet$join","violet$reply"},
      {"class_459","violet$keys"},
      {"class_8673","violet$announce"},
      {"class_4264", "violet$button"},
      {"class_442", "violet$title"},
      {"class_4603", "violet$totem","violet$popItem"},
      {"class_338", "violet$journal"},
      {"class_757", "violet$zoom"},
      {"class_437", "violet$backdrop"},
      {"class_1163", "violet$leaves"},
      {"class_312", "violet$mouse"},
      {"class_327", "nameProtect$ordered", "nameProtect$string", "nameProtect$visitable"},
      {"class_341", "nameProtect$chat"},
      {"class_408", "nameProtect$localCommand"},
      {"class_315", "nameProtect$registerKey"},
      {"class_310", "nameProtect$tick"},
      {"class_9975", "violet$nightSky"},
      {"class_636", "violet$attack"},
      {"class_759", "violet$hand", "violet$pop"},
      {"class_9976", "violet$visualWeather", "violet$world"},
      {"class_758", "violet$nightHorizon"},
      {"class_1796$class_1797", "violet$endTick"},
      {"class_1796", "violet$remaining"},
      {"class_332", "violet$cooldown"},
      {
        "class_329",
        "violet$hud",
        "violet$effects",
        "violet$crosshair",
        "violet$hotbar",
        "violet$board",
        "violet$measureBoard"
      }
    };
    for (var spec : expected) {
      Class<?> target = Class.forName("net.minecraft." + spec[0], false, cl);
      for (int i = 1; i < spec.length; i++) {
        String handler = spec[i];
        if (Arrays.stream(target.getDeclaredMethods())
            .noneMatch(m -> m.getName().contains(handler)))
          throw new AssertionError("Missing mixin handler: " + handler);
      }
      System.out.println("Transformed " + spec[0]);
    }
    Class.forName("ua.nameprotect.SettingsScreen", false, cl);
    Class.forName("ua.violet.VisualMenu", false, cl);
    Class.forName("ua.violet.FriendsScreen", false, cl);
    System.out.println("All 26 mixins and three settings screens loaded under Fabric Loader.");
    // Isolate the options registration test from graphical startup: construct vanilla
    // GameOptions with an empty temporary test directory after Minecraft registry bootstrap.
    Class.forName("net.minecraft.class_155", true, cl).getMethod("method_36208").invoke(null);
    Class.forName("net.minecraft.class_2966", true, cl).getMethod("method_12851").invoke(null);
    if(net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("fabric-networking-api-v1")){
      Class.forName("net.fabricmc.fabric.impl.networking.NetworkingImpl",true,cl).getMethod("init").invoke(null);
      System.out.println("Real Fabric networking codecs initialized");
    }
    Class.forName("ua.violet.WireTest",true,cl).getMethod("run").invoke(null);
    Class<?> gameOptions = Class.forName("net.minecraft.class_315", true, cl);
    Class<?> client = Class.forName("net.minecraft.class_310", false, cl);
    File folder = Path.of(args[0], "key-test").toAbsolutePath().toFile();
    folder.mkdirs();
    Object options = gameOptions.getConstructor(client, File.class).newInstance(null, folder);
    Object[] all = (Object[]) gameOptions.getField("field_1839").get(options);
    int found = 0, violet = 0;
    for (Object key : all) {
      Object name = key.getClass().getMethod("method_1431").invoke(key);
      if (name.equals("NameProtect")) found++;
      if (name.equals("Violet Visuals")) violet++;
    }
    if (violet != 1) throw new AssertionError("Violet keys: " + violet);
    if (found != 1) throw new AssertionError("Registered bindings: " + found);
    System.out.println("Verified both actual GameOptions key bindings.");
    Class<?> main = Class.forName("ua.violet.VioletVisuals", true, cl);
    main.getMethod("onInitializeClient").invoke(main.getConstructor().newInstance());
    boolean personal=args[1].equals("Personal");
    String configFolder=personal?"violet-1-personal":"violet-1-review";
    var settingsPath=Path.of(args[0],"config",configFolder,"violetvisuals.properties");
    if (!java.nio.file.Files.exists(settingsPath))
      throw new AssertionError("Missing visual config");
    var opts=new java.util.Properties();
    try(var reader=java.nio.file.Files.newBufferedReader(settingsPath)){opts.load(reader);}
    for(String feature:new String[]{"MENU","PLACEMENT","BAR","SKY","PRECISE","FRIENDS","WEATHER"})
      if(!opts.getProperty(feature).equals(personal?"1":"0"))throw new AssertionError(feature);
    if(!opts.getProperty("PET").equals(personal?"5":"0"))throw new AssertionError("Pet");
    System.out.println("Confirmed fresh defaults "+configFolder);
    var stackClass = Class.forName("net.minecraft.class_1799", true, cl);
    var item = Class.forName("net.minecraft.class_1802", true, cl).getField("field_8477").get(null);
    var stack =
        stackClass
            .getConstructor(Class.forName("net.minecraft.class_1935", true, cl))
            .newInstance(item);
    var managerClass = Class.forName("net.minecraft.class_1796", true, cl);
    var manager = managerClass.getConstructor().newInstance();
    managerClass.getMethod("method_62835", stackClass, int.class).invoke(manager, stack, 80);
    var remaining = managerClass.getMethod("violet$remaining", stackClass);
    if (!Integer.valueOf(80).equals(remaining.invoke(manager, stack)))
      throw new AssertionError("Initial cooldown");
    managerClass.getMethod("method_7903").invoke(manager);
    if (!Integer.valueOf(79).equals(remaining.invoke(manager, stack)))
      throw new AssertionError("Tick cooldown");
    System.out.println(
        "Verified vanilla cooldown is measured from the live manager (80 -> 79 ticks).");
    Class<?> sinkClass = Class.forName("ua.violet.CombatHud$Sink", true, cl);
    int[] data = new int[3];
    Object sink =
        java.lang.reflect.Proxy.newProxyInstance(
            cl,
            new Class[] {sinkClass},
            (obj, m, a) -> {
              data[0]++;
              data[1] = (int) a[1];
              data[2] = (int) a[2];
              return null;
            });
    var collect = managerClass.getMethod("violet$collect", sinkClass);
    collect.invoke(manager, sink);
    if (!Arrays.equals(data, new int[] {1, 79, 80})) throw new AssertionError("table entry");
    for (int i = 0; i < 79; i++) managerClass.getMethod("method_7903").invoke(manager);
    collect.invoke(manager, sink);
    if (data[0] != 1) throw new AssertionError("expired cooldown row");
    System.out.println("Cooldown table 79/80 and expiry verified.");
    Class.forName("ua.violet.Layout", false, cl);
    Class<?> protect = Class.forName("ua.nameprotect.NameProtect", true, cl);
    if ((Boolean)protect.getMethod("enabled").invoke(null)) throw new AssertionError("Name masking enabled on first start");
    Object init = protect.getConstructor().newInstance();
    protect.getMethod("onInitializeClient").invoke(init);
    Class<?> command = Class.forName("ua.nameprotect.LocalCommand", true, cl);
    var handle = command.getMethod("handle", String.class);
    if (!Boolean.TRUE.equals(handle.invoke(null, "/nameprotect set TestAlias")))
      throw new AssertionError("local routing");
    if (!"TestAlias".equals(protect.getMethod("alias").invoke(null)))
      throw new AssertionError("live alias");
    if (!Boolean.TRUE.equals(handle.invoke(null, "/nameprotect off")))
      throw new AssertionError("off routing");
    if (!Boolean.FALSE.equals(protect.getMethod("enabled").invoke(null)))
      throw new AssertionError("live off");
    if (!Boolean.FALSE.equals(handle.invoke(null, "/say test")))
      throw new AssertionError("unrelated command consumed");
    var settings = Path.of(args[0], "config", configFolder,"nameprotect.properties");
    var props = new java.util.Properties();
    try (var reader = java.nio.file.Files.newBufferedReader(settings)) {
      props.load(reader);
    }
    if (!"TestAlias".equals(props.getProperty("alias"))
        || !"false".equals(props.getProperty("enabled")))
      throw new AssertionError("saved settings");
    System.out.println(
        "Verified local command updates runtime state and persistent configuration; unrelated"
            + " commands are untouched.");
  }
}
