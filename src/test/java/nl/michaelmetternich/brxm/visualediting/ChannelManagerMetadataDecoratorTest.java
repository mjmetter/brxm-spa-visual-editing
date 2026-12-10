package nl.michaelmetternich.brxm.visualediting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilderFactory;

import org.hippoecm.hst.content.beans.standard.HippoBean;
import org.hippoecm.hst.content.beans.standard.HippoDocumentBean;
import org.hippoecm.hst.core.component.HstRequest;
import org.hippoecm.hst.core.component.HstResponse;
import org.hippoecm.hst.core.pagemodel.model.MetadataContributable;
import org.hippoecm.hst.core.request.HstRequestContext;
import org.hippoecm.hst.core.sitemenu.CommonMenu;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Node;

class ChannelManagerMetadataDecoratorTest {

    private static final String HANDLE_ID = "0a1b2c3d-4e5f-6789-abcd-ef0123456789";

    private static Document dom;

    private final ChannelManagerMetadataDecorator decorator = new ChannelManagerMetadataDecorator();
    private final FakeModel model = new FakeModel();

    @BeforeAll
    static void createDom() throws Exception {
        dom = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
    }

    @Nested
    class ComponentWindows {

        private final HstRequestContext context = mock(HstRequestContext.class);
        private final HstRequest request = mock(HstRequest.class);
        private final HstResponse response = mock(HstResponse.class);

        ComponentWindows() {
            when(request.getRequestContext()).thenReturn(context);
        }

        @Test
        void liveRequestGetsNoMetadataAndDoesNotReadTheResponse() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(false);

            decorator.decorateComponentWindowMetadata(request, response, model);

            assertTrue(model.getMetadataMap().isEmpty());
            verifyNoInteractions(response);
        }

        @Test
        void previewRequestCopiesPreambleAndEpilogueCommentsInOrder() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);
            when(response.getPreambleNodes()).thenReturn(nodes(
                    dom.createComment("{\"HST-Type\":\"PAGE-META-DATA\"}"),
                    dom.createComment("{\"HST-Type\":\"CONTAINER_ITEM_COMPONENT\"}")));
            when(response.getEpilogueNodes()).thenReturn(nodes(
                    dom.createComment("{\"HST-End\":\"true\"}")));

            decorator.decorateComponentWindowMetadata(request, response, model);

            assertEquals(List.of(
                    comment("{\"HST-Type\":\"PAGE-META-DATA\"}"),
                    comment("{\"HST-Type\":\"CONTAINER_ITEM_COMPONENT\"}")),
                    model.getMetadata("beginNodeSpan"));
            assertEquals(List.of(comment("{\"HST-End\":\"true\"}")), model.getMetadata("endNodeSpan"));
            assertEquals(2, model.getMetadataMap().size());
        }

        @Test
        void previewRequestSkipsNodesThatAreNotComments() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);
            when(response.getPreambleNodes()).thenReturn(nodes(
                    dom.createElement("script"),
                    dom.createComment("kept"),
                    dom.createTextNode("text")));

            decorator.decorateComponentWindowMetadata(request, response, model);

            assertEquals(List.of(comment("kept")), model.getMetadata("beginNodeSpan"));
        }

        @Test
        void previewRequestWithoutCommentsAddsNoKeys() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);
            when(response.getPreambleNodes()).thenReturn(null);
            when(response.getEpilogueNodes()).thenReturn(nodes(dom.createElement("div")));

            decorator.decorateComponentWindowMetadata(request, response, model);

            assertTrue(model.getMetadataMap().isEmpty());
        }

        @Test
        void previewRequestWithEmptyListsAddsNoKeys() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);
            when(response.getPreambleNodes()).thenReturn(List.of());
            when(response.getEpilogueNodes()).thenReturn(List.of());

            decorator.decorateComponentWindowMetadata(request, response, model);

            assertTrue(model.getMetadataMap().isEmpty());
        }
    }

    @Nested
    class Documents {

        private final HstRequestContext context = mock(HstRequestContext.class);
        private final HippoDocumentBean document = mock(HippoDocumentBean.class);

        Documents() {
            when(document.getCanonicalHandleUUID()).thenReturn(HANDLE_ID);
        }

        @Test
        void liveRequestGetsNoManageContentLink() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(false);

            decorator.decorateContentMetadata(context, document, model);

            assertTrue(model.getMetadataMap().isEmpty());
            verifyNoInteractions(document);
        }

        @Test
        void previewRequestAddsManageContentLinkWithTheHandleId() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);

            decorator.decorateContentMetadata(context, document, model);

            assertEquals(
                    List.of(comment("{\"HST-Type\":\"MANAGE_CONTENT_LINK\",\"uuid\":\"" + HANDLE_ID + "\"}")),
                    model.getMetadata("beginNodeSpan"));
            assertEquals(1, model.getMetadataMap().size());
        }

        @Test
        void previewRequestIgnoresBeansThatAreNotDocuments() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);
            final HippoBean folder = mock(HippoBean.class);

            decorator.decorateContentMetadata(context, folder, model);

            assertTrue(model.getMetadataMap().isEmpty());
        }

        @Test
        void previewRequestIgnoresNullBean() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);

            decorator.decorateContentMetadata(context, null, model);

            assertTrue(model.getMetadataMap().isEmpty());
        }

        @Test
        void previewRequestIgnoresDocumentWithoutHandle() {
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);
            when(document.getCanonicalHandleUUID()).thenReturn(null);

            decorator.decorateContentMetadata(context, document, model);

            assertTrue(model.getMetadataMap().isEmpty());
            verify(document).getCanonicalHandleUUID();
        }
    }

    @Nested
    class Menus {

        @Test
        void menusAreNeverDecoratedEvenInPreview() {
            final HstRequestContext context = mock(HstRequestContext.class);
            when(context.isChannelManagerPreviewRequest()).thenReturn(true);
            final CommonMenu menu = mock(CommonMenu.class);

            decorator.decorateCommonMenuMetadata(context, menu, model);

            assertTrue(model.getMetadataMap().isEmpty());
            verifyNoInteractions(menu);
        }
    }

    private static List<Node> nodes(Node... nodes) {
        return new ArrayList<>(List.of(nodes));
    }

    private static Map<String, String> comment(String data) {
        return Map.of("type", "comment", "data", data);
    }

    /** The Page Model API's metadata holder, reduced to a map. */
    private static final class FakeModel implements MetadataContributable {

        private final Map<String, Object> metadata = new LinkedHashMap<>();

        @Override
        public Map<String, Object> getMetadataMap() {
            return metadata;
        }

        @Override
        public void putMetadata(String name, Object value) {
            metadata.put(name, value);
        }

        @Override
        public Object getMetadata(String name) {
            return metadata.get(name);
        }

        @Override
        public Object removeMetadata(String name) {
            return metadata.remove(name);
        }

        @Override
        public void clearMetadataMap() {
            metadata.clear();
        }
    }
}
