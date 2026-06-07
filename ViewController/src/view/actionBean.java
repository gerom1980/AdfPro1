package view;

import javax.faces.event.ValueChangeEvent;

public class actionBean {
    public actionBean() {
    }

    public void setVals(ValueChangeEvent valueChangeEvent) {
        // Add event code here...
        System.err.println("opt.CheckVal ---- " + ADFUtils.evaluateEL("#{opt.CheckVal}"));
        System.err.println("opt.Description1 ---- " + ADFUtils.evaluateEL("#{opt.Description1}"));
        System.err.println("opt.Id ---- " + ADFUtils.evaluateEL("#{opt.Id}"));
    }
    
    public void setVals1(ValueChangeEvent valueChangeEvent) {
        // Add event code here...
        System.err.println("row.CheckVal ---- " + ADFUtils.evaluateEL("#{row.CheckVal}"));
        System.err.println("row.Description1 ---- " + ADFUtils.evaluateEL("#{row.Description1}"));
        System.err.println("row.Id ---- " + ADFUtils.evaluateEL("#{row.Id}"));
    }
}
