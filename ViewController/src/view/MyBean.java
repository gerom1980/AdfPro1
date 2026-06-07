package view;

import javax.faces.event.ActionEvent;
import oracle.adf.view.rich.context.AdfFacesContext;
import oracle.adf.view.rich.event.ClientListenerSet;

import java.util.Map;
import javax.faces.bean.ViewScoped;
import javax.faces.bean.ManagedBean;

import oracle.adf.view.rich.render.ClientEvent;

@ManagedBean(name = "myBean")
@ViewScoped
public class MyBean {

    private double startX;
    private double startY;
    private double endX;
    private double endY;

    public void onArrowDrawn(ClientEvent event) {
        Map<String, Object> params = event.getParameters();
        startX = ((Number) params.get("startX")).doubleValue();
        startY = ((Number) params.get("startY")).doubleValue();
        endX = ((Number) params.get("endX")).doubleValue();
        endY = ((Number) params.get("endY")).doubleValue();

        System.out.println("Arrow drawn from (" + startX + "," + startY + ") to (" + endX + "," + endY + ")");
        // You can now store in DB, update model, trigger logic, etc.
    }

    // Getters and Setters if needed
}

