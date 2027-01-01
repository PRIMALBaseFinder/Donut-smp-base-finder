package primal.basefinder.gui;

import primal.basefinder.hud.Hud;
import primal.basefinder.modules.Module;

final class Hudlike {
    static boolean is(Module m) { return Hud.ELEMENTS.contains(m); }
}
