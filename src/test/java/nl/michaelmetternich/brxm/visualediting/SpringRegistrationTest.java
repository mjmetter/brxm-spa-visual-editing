package nl.michaelmetternich.brxm.visualediting;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;

import org.hippoecm.hst.core.pagemodel.container.MetadataDecorator;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Checks the Spring override that registers the decorator, without starting brXM: it is on the
 * path brXM scans, it calls addMetadataDecorator on the Page Model API valve, and the class it
 * names exists and is a MetadataDecorator.
 */
class SpringRegistrationTest {

    private static final String OVERRIDE =
            "/META-INF/hst-assembly/overrides/addon/org/hippoecm/hst/pagemodelapi/v10/channel-manager-metadata.xml";

    @Test
    void overrideRegistersTheDecoratorOnThePageModelValve() throws Exception {
        final Document xml = parse();

        assertEquals("pageModelAggregationValve", propertyOf(xml, "targetObject", "ref"));
        assertEquals("addMetadataDecorator", propertyOf(xml, "targetMethod", "value"));

        final List<String> classes = new ArrayList<>();
        final NodeList beans = xml.getElementsByTagName("bean");
        for (int i = 0; i < beans.getLength(); i++) {
            classes.add(((Element) beans.item(i)).getAttribute("class"));
        }
        assertEquals(List.of(
                "org.springframework.beans.factory.config.MethodInvokingFactoryBean",
                ChannelManagerMetadataDecorator.class.getName()), classes);
    }

    @Test
    void registeredClassIsAMetadataDecoratorWithAPublicNoArgConstructor() throws Exception {
        final Class<?> type = Class.forName(ChannelManagerMetadataDecorator.class.getName());

        assertNotNull(type.getConstructor().newInstance());
        assertEquals(true, MetadataDecorator.class.isAssignableFrom(type));
    }

    private static Document parse() throws Exception {
        try (InputStream in = SpringRegistrationTest.class.getResourceAsStream(OVERRIDE)) {
            assertNotNull(in, "override not on the classpath at " + OVERRIDE);
            final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setNamespaceAware(true);
            return factory.newDocumentBuilder().parse(in);
        }
    }

    private static String propertyOf(Document xml, String name, String attribute) {
        final NodeList properties = xml.getElementsByTagName("property");
        for (int i = 0; i < properties.getLength(); i++) {
            final Element property = (Element) properties.item(i);
            if (name.equals(property.getAttribute("name"))) {
                return property.getAttribute(attribute);
            }
        }
        return null;
    }
}
