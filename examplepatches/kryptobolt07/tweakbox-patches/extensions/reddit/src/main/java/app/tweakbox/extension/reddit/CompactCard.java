package app.tweakbox.extension.reddit;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Reddit's CLASSIC layout has one nested content cell followed by the ordinary actions. */
final class CompactCard {
    private CompactCard() {}

    private static JSONObject cell(String type, String id) throws JSONException {
        return new JSONObject().put("__typename", type).put("id", ArchiveModel.cellId(type, id));
    }

    static JSONObject convert(JSONObject group, JSONObject row) throws JSONException {
        String id = group.getString("groupId");
        JSONArray cells = group.getJSONArray("cells");
        JSONObject thumbnail = cell("ClassicThumbnailCell", id).put("isVideo", false)
                .put("path", ArchiveModel.permalink(row)).put("image", JSONObject.NULL)
                .put("linkDomain", JSONObject.NULL).put("linkTitle", JSONObject.NULL);
        JSONObject content = cell("ClassicCell", id).put("thumbnailCell", thumbnail)
                .put("previewTextCell", JSONObject.NULL).put("flairCell", JSONObject.NULL)
                .put("indicatorsCell", JSONObject.NULL);
        JSONArray output = new JSONArray().put(content);
        for (int i = 0; i < cells.length(); i++) {
            JSONObject part = cells.getJSONObject(i);
            JSONObject source = null;
            switch (part.getString("__typename")) {
                case "MetadataCell":
                    content.put("metadataCell", cell("ClassicMetadataCell", id)
                            .put("createdAt", part.get("createdAt")).put("subredditName", part.get("detailsString"))
                            .put("color", part.get("color")).put("iconPath", part.optString("iconPath", ""))
                            .put("isIconDisplayed", true).put("statusIndicators", part.get("statusIndicators"))
                            .put("modUserNoteLabel", JSONObject.NULL));
                    break;
                case "TitleCell": content.put("titleCell", part); break;
                case "FlairCell": content.put("flairCell", part); break;
                case "IndicatorsCell": content.put("indicatorsCell", part); break;
                case "PreviewTextCell": content.put("previewTextCell", part); break;
                case "LegacyVideoCell":
                    thumbnail.put("isVideo", true);
                    source = part.optJSONObject("preview");
                    break;
                case "GalleryCell": source = part.getJSONArray("pages").getJSONObject(0).optJSONObject("image"); break;
                case "LinkCell":
                    thumbnail.put("linkDomain", part.opt("domain")).put("path", part.opt("path"));
                    // Fall through to use the same safe source, including its blur, as the full card.
                case "ImageCell": source = part.optJSONObject("media"); break;
                case "ActionCell": case "MarginCell": output.put(part); break;
            }
            if (source != null) thumbnail.put("image", source);
        }
        JSONArray shapes = new JSONArray();
        for (int i = 0; i < output.length(); i++) {
            shapes.put(new JSONObject().put("__typename", output.getJSONObject(i).get("__typename")));
        }
        return group.put("cells", output).put("crosspostCells", shapes);
    }
}
