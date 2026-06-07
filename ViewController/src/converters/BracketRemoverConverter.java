package converters;

 import javax.faces.application.FacesMessage;
import javax.faces.component.UIComponent;
import javax.faces.context.FacesContext;
import javax.faces.convert.Converter;
import javax.faces.convert.ConverterException;
import javax.faces.convert.FacesConverter;

@FacesConverter("bracketRemoverConverter")
public class BracketRemoverConverter implements Converter {

    @Override
    public Object getAsObject(FacesContext context, UIComponent component, String value) {
        System.err.print("value >>> " + value);
        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        String cleaned = value.trim();

        // Remove surrounding square brackets if present: "[12345]" → "12345"
        if (!cleaned.startsWith("[") || !cleaned.endsWith("]")) {
            cleaned = cleaned.substring(1, cleaned.length() - 1).trim();
           //cleaned = "[" + cleaned + "]";
        }

        try {
            // Since your binding is Number (oracle.jbo.domain.Number), convert to Number
            return new oracle.jbo.domain.Number(cleaned);
        } catch (Exception e) {
            // If it's a plain Integer/Long field, you can also return Integer/Long:
            // return Long.valueOf(cleaned);

            FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Conversion Error",
                    "Not a valid number: " + value);
            throw new ConverterException(msg);
        }
    }

    @Override
    public String getAsString(FacesContext context, UIComponent component, Object value) {
        if (value == null) {
            return "";
        }

        // When displaying, just show the clean value (no brackets)
        return value.toString();
    }
}