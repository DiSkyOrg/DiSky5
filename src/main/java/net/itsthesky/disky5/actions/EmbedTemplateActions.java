package net.itsthesky.disky5.actions;

import net.dv8tion.jda.api.EmbedBuilder;
import net.itsthesky.disky5.annotations.Effect;
import net.itsthesky.disky5.annotations.docs.Documentation;
import net.itsthesky.disky5.api.embeds.EmbedTemplates;

public final class EmbedTemplateActions {

    private EmbedTemplateActions() {}

    @Effect("register [the] [discord] embed template [named] %string% (with|from|using) %embedbuilder%")
    @Documentation(
        name = "Register Embed Template",
        description = {"Stores a copy of an embed under a name (case-insensitive); registering the same name "
                + "again replaces it. Changing the original afterwards does not change the template.",
            "Templates live in memory until the server stops. Reloading a script keeps them, so register "
                + "them in 'on load' to have them refreshed by a reload."},
        examples = {"set {_embed} to a new discord embed",
            "set color of {_embed} to orange",
            "set footer of {_embed} to \"My server\"",
            "register embed template named \"default\" with {_embed}"},
        since = "5.0.0-b3")
    public static void registerEmbedTemplate(String name, EmbedBuilder embed) {
        EmbedTemplates.register(name, embed);
    }

    @Effect("unregister [the] [discord] embed template[s] [named] %strings%")
    @Documentation(
        name = "Unregister Embed Template",
        description = "Forgets the embed templates with these names. Unknown names are ignored.",
        examples = "unregister embed template \"default\"",
        since = "5.0.0-b3")
    public static void unregisterEmbedTemplate(String[] names) {
        for (String name : names)
            EmbedTemplates.unregister(name);
    }
}
