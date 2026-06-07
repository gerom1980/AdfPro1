package view;

import java.util.List;

import javax.faces.model.SelectItem;

public class SearchElement {
    private String elementName;
    private int elementType;
    private int elementSeq;
    private String valOf;
    private String dependOn;
    private List<SelectItem> jsonList;

    // Getters and setters
    public void setElementName(String elementName) {
        this.elementName = elementName;
    }

    public String getElementName() {
        return elementName;
    }

    public void setElementType(int elementType) {
        this.elementType = elementType;
    }

    public int getElementType() {
        return elementType;
    }

    public void setElementSeq(int elementSeq) {
        this.elementSeq = elementSeq;
    }

    public int getElementSeq() {
        return elementSeq;
    }

    public void setValOf(String valOf) {
        this.valOf = valOf;
    }

    public String getValOf() {
        return valOf;
    }

    public void setDependOn(String dependOn) {
        this.dependOn = dependOn;
    }

    public String getDependOn() {
        return dependOn;
    }

    public void setJsonList(List<SelectItem> jsonList) {
        this.jsonList = jsonList;
    }

    public List<SelectItem> getJsonList() {
        return jsonList;
    }
}
