package demo.sec.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import demo.sec.db.InvoiceRepository;
import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class ImportService {
    private final InvoiceRepository invoices;
    private final ObjectMapper typed;

    public ImportService(InvoiceRepository invoices) {
        this.invoices = invoices;
        PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType(Object.class)
                .allowIfSubTypeIsArray()
                .allowIfSubType("java.util.")
                .allowIfSubType("demo.sec.")
                .build();
        this.typed = new ObjectMapper();
        this.typed.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL);
    }

    public List<Integer> importXml(byte[] xml, int ownerId) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        Document doc = factory.newDocumentBuilder().parse(new ByteArrayInputStream(xml));
        NodeList nodes = doc.getElementsByTagName("invoice");
        java.util.ArrayList<Integer> ids = new java.util.ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            ids.add(invoices.insert(text(e, "customer"), text(e, "memo"), text(e, "amount"), ownerId));
        }
        return ids;
    }

    private static String text(Element parent, String tag) {
        return parent.getElementsByTagName(tag).item(0).getTextContent();
    }

    public Object importTyped(String json) throws Exception {
        return typed.readValue(json, Object.class);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> importPlain(String json) throws Exception {
        return new ObjectMapper().readValue(json, Map.class);
    }
}
