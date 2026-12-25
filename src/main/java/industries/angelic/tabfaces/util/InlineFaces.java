package industries.angelic.tabfaces.util;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.gui.FontRenderer;

import com.mojang.authlib.GameProfile;

import industries.angelic.tabfaces.TabFaces;

/**
 * Faces inside plain strings, for text that other mods measure and draw. The player is written into the string as
 * formatting codes, which take no space, followed by spaces for the face. The font renderer takes the codes out again
 * and draws the face there.
 */
public class InlineFaces {

    /** As wide as a face and the gap after it. */
    public static final String SPACE = "   ";

    // Spells "face", then the id's 32 hex digits
    private static final String MARK = "\u00a7f\u00a7a\u00a7c\u00a7e";
    private static final int MARK_LENGTH = MARK.length() + 64;

    private static final Map<UUID, GameProfile> PROFILES = new ConcurrentHashMap<>();

    /** The text with the player's face before it. */
    public static String before(GameProfile player, String text) {
        UUID key = player.getId() != null ? player.getId()
            : UUID.nameUUIDFromBytes(("TabFaces:" + player.getName()).getBytes(StandardCharsets.UTF_8));
        PROFILES.put(key, player);

        StringBuilder marked = new StringBuilder(MARK_LENGTH + SPACE.length() + text.length()).append(MARK);
        String digits = String.format("%016x%016x", key.getMostSignificantBits(), key.getLeastSignificantBits());
        for (int i = 0; i < digits.length(); ++i) {
            marked.append('\u00a7')
                .append(digits.charAt(i));
        }
        return marked.append(SPACE)
            .append(text)
            .toString();
    }

    /** Draws the faces in a text about to be drawn and returns the text without their codes. */
    public static String draw(FontRenderer font, String text, int x, int y, int color) {
        if (text == null || text.length() < MARK_LENGTH) {
            return text;
        }
        int index;
        while ((index = text.indexOf(MARK)) >= 0 && index + MARK_LENGTH <= text.length()) {
            GameProfile player = readPlayer(text, index + MARK.length());
            text = text.substring(0, index) + text.substring(index + MARK_LENGTH);
            if (player != null) {
                // As the font renderer reads it, no alpha means opaque
                float alpha = (color & 0xFC000000) == 0 ? 1.0F : (color >>> 24) / 255.0F;
                ClientUtil.drawPlayerFace(
                    TabFaces.varInstanceClient.clientRegistry.getProfileResourceLocation(player),
                    x + font.getStringWidth(text.substring(0, index)),
                    y,
                    alpha);
            }
        }
        return text;
    }

    private static GameProfile readPlayer(String text, int start) {
        StringBuilder digits = new StringBuilder(32);
        for (int i = start + 1; i < start + 64; i += 2) {
            digits.append(text.charAt(i));
        }
        UUID key = Util.parseUuid(digits.toString());
        return key == null ? null : PROFILES.get(key);
    }
}
