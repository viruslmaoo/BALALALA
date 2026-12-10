package com.cracktier;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Adds the CrackTiers menu behind the "Configure" button in Mod Menu. */
public class CrackTiersModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return CrackTiersScreen::new;
    }
}
