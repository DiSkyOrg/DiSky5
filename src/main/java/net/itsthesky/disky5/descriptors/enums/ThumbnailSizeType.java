package net.itsthesky.disky5.descriptors.enums;

import net.dv8tion.jda.api.components.thumbnail.Thumbnail;
import net.itsthesky.disky5.annotations.SkriptEnum;
import net.itsthesky.disky5.annotations.docs.Documentation;

@SkriptEnum(name = "thumbnailsize", jda = Thumbnail.Size.class)
@Documentation(
    name = "Thumbnail Size",
    description = "How large a thumbnail is: large, medium or small. The responsive sizes (large responsive, medium responsive) shrink on narrow screens.",
    examples = "set thumbnail size of {_t} to small",
    since = "5.0.0-b2")
public final class ThumbnailSizeType {
}
