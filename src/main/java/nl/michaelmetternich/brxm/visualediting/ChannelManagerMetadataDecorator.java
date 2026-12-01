package nl.michaelmetternich.brxm.visualediting;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.hippoecm.hst.content.beans.standard.HippoBean;
import org.hippoecm.hst.content.beans.standard.HippoDocumentBean;
import org.hippoecm.hst.core.component.HstRequest;
import org.hippoecm.hst.core.component.HstResponse;
import org.hippoecm.hst.core.pagemodel.container.MetadataDecorator;
import org.hippoecm.hst.core.pagemodel.model.MetadataContributable;
import org.hippoecm.hst.core.request.HstRequestContext;
import org.hippoecm.hst.core.sitemenu.CommonMenu;
import org.w3c.dom.Comment;
import org.w3c.dom.Node;

/**
 * Makes the Page Model API carry what the Experience manager needs for visual editing of a
 * headless (SPA) channel, in the format the Bloomreach SPA SDK reads (meta.beginNodeSpan /
 * meta.endNodeSpan, each a list of {type: "comment", data: "..."}).
 *
 * The community edition (16.1) has the hook (MetadataDecorator) and the CMS already writes the
 * channel-manager comments (page meta-data, component meta-data) as preamble/epilogue on each
 * component window, but nothing copies them into the Page Model API. This does, and adds the
 * classic MANAGE_CONTENT_LINK comment (the manageContent tag's) to every document, so the SDK's
 * manage-content button works.
 *
 * Only active for Experience manager preview requests; the live Page Model API is unchanged.
 * Registered in META-INF/hst-assembly/overrides/addon/org/hippoecm/hst/pagemodelapi/v10/.
 */
public class ChannelManagerMetadataDecorator implements MetadataDecorator {

    private static final String BEGIN = "beginNodeSpan";
    private static final String END = "endNodeSpan";

    @Override
    public void decorateComponentWindowMetadata(HstRequest request, HstResponse response, MetadataContributable model) {
        if (!request.getRequestContext().isChannelManagerPreviewRequest()) {
            return;
        }
        putComments(model, BEGIN, response.getPreambleNodes());
        putComments(model, END, response.getEpilogueNodes());
    }

    @Override
    public void decorateContentMetadata(HstRequestContext context, HippoBean bean, MetadataContributable model) {
        if (!context.isChannelManagerPreviewRequest() || !(bean instanceof HippoDocumentBean)) {
            return;
        }
        final String handleId = ((HippoDocumentBean) bean).getCanonicalHandleUUID();
        if (handleId == null) {
            return;
        }
        final String data = "{\"HST-Type\":\"MANAGE_CONTENT_LINK\",\"uuid\":\"" + handleId + "\"}";
        model.putMetadata(BEGIN, List.of(Map.of("type", "comment", "data", data)));
    }

    @Override
    public void decorateCommonMenuMetadata(HstRequestContext context, CommonMenu menu, MetadataContributable model) {
        // no menus on this site
    }

    private static void putComments(MetadataContributable model, String key, List<Node> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return;
        }
        final List<Map<String, String>> comments = new ArrayList<>();
        for (Node node : nodes) {
            if (node instanceof Comment) {
                comments.add(Map.of("type", "comment", "data", ((Comment) node).getData()));
            }
        }
        if (!comments.isEmpty()) {
            model.putMetadata(key, comments);
        }
    }
}
