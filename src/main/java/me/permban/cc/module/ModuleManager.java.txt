package me.permaban.cc.module;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public void init() {
        modules.add(new SpeedModule());
    }

    public void tick() {
        for (Module m : modules) if (m.isEnabled()) m.tick();
    }

    public <T extends Module> T get(Class<T> clazz) {
        for (Module m : modules) if (clazz.isInstance(m)) return clazz.cast(m);
        return null;
    }
}