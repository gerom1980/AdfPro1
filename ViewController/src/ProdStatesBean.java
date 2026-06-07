import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintStream;

import java.io.UnsupportedEncodingException;

import java.math.BigDecimal;

import java.net.HttpURLConnection;
import java.net.URL;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;

import java.util.Map;
import java.util.Random;

import java.util.Set;

import javax.faces.bean.ManagedBean;
import javax.faces.bean.RequestScoped;
import javax.faces.context.FacesContext;
import javax.faces.event.ActionEvent;

import javax.faces.event.ValueChangeEvent;
import javax.faces.model.SelectItem;

import oracle.adf.model.BindingContext;
import oracle.adf.model.binding.DCBindingContainer;

import oracle.adf.view.rich.component.rich.nav.RichCommandButton;

import org.apache.myfaces.trinidad.event.SelectionEvent;

import org.apache.myfaces.trinidad.render.ExtendedRenderKitService;

import org.json.JSONArray;
import org.json.JSONObject;

import view.ADFUtils;
import view.ELUtils;
import view.SearchElement;

import javax.faces.context.FacesContext;

import oracle.adf.model.AttributeBinding;
import oracle.adf.share.ADFContext;
import oracle.adf.view.rich.render.ClientEvent;

import org.apache.myfaces.trinidad.render.ExtendedRenderKitService;
import org.apache.myfaces.trinidad.util.Service;

@ManagedBean(name = "prodStatesBean")
@RequestScoped
public class ProdStatesBean {
    //private List<ProdState> states;
    //private List<State> states1;
    private List<JSONObject> JSONObjectList;
    private List<Map<String, Object>> stateList;
    private Set<String> StateVal = new HashSet<>();
    private Set<String> JobIdVal = new HashSet<>();

    private int i;
    private JSONArray jsonArray;

    private String selectedId;
    private List<SearchElement> elements;


    public void setSelectedId(String selectedId) {
        this.selectedId = selectedId;
    }

    public String getSelectedId() {
        return selectedId;
    }

    public ProdStatesBean() {
        //fetchProdStates();
    }

    public List<SearchElement> getElements() {
        return elements;
    }

    public void fetchJsonArray() {
//        System.err.println("---- fetchJsonArray --22--");
        stateList = new ArrayList<>();

//        System.err.println("param>>>>" + ADFUtils.getELValue("#{pageFlowScope.param}"));
//        System.err.println("stateId>>>>" + ADFUtils.getELValue("#{pageFlowScope.stateId}"));
        try {

            String query =
                "{\n" +
                "  \"query\": \"query GetRecord($table: String!, $column: String!, $value: String!) { getRecord(table: $table, column: $column, value: $value) }\",\n" +
                "  \"variables\": {\n" + "    \"table\": \"PROD_STATES\",\n" + "    \"column\": \"PROD_FLOW_ID\",\n" +
                "    \"value\": \"" + ADFUtils.getELValue("#{pageFlowScope.param}").toString() + "\"\n" + "  }\n" + "}";
//            System.err.println(query);
            URL url = new URL("http://localhost:4000/graphql/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            conn.getOutputStream().write(query.getBytes());

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String response = br.readLine();
            br.close();

            JSONObject jsonResponse = new JSONObject(response);
            String jsonArray = jsonResponse.getJSONObject("data").getString("getRecord");
//            System.out.println(">>>>>" + jsonArray);


            JSONArray recordsArray = new JSONArray(jsonArray);


            setJsonArray(recordsArray);

//            System.err.println(">>> fetchJsonArray CALLED <<<");
//            System.err.println(">>> stateList size: " + stateList.size());


        } catch (Exception e) {
            e.printStackTrace();

        }
    }


    public List<Map<String, Object>> getStateList() {
        return stateList;
    }

    public void saveAction(ActionEvent actionEvent) {
        // Add event code here...
        ADFUtils.findOperation("Commit").execute();

        /*    Random random = new Random();
          ADFUtils.setELValue("#{pageFlowScope.randVal}",  random.nextInt(100) + 1);  */
    }

    public void setCurrentRow(SelectionEvent selectionEvent) {
        // Add event code here...
        //  ELUtils.invokeMethodExpression("#{bindings.PROD_CONFIGView1.collectionModel.makeCurrent}", null, new Class<?>[]{}, new Object[]{});
        ADFUtils.invokeEL("#{bindings.PROD_CONFIGView1.collectionModel.makeCurrent}",
                          new Class[] { SelectionEvent.class }, new Object[] { selectionEvent });
        //System.err.println(ADFUtils.getELValue("#{bindings.Id.inputValue}"));

        ADFUtils.setELValue("#{pageFlowScope.Id}", ADFUtils.getELValue("#{bindings.Id.inputValue}"));
        System.err.println(ADFUtils.getELValue(">>>>>>>>>>>>#{pageFlowScope.Id}>>>>>>>>>>>>>>>"));

    }

    public void setI(int i) {
        this.i = i;
    }

    public int getI() {
        return i;
    }

    public void fetchJsonSearchArray() {
        System.err.println("---- fetchJsonSearchArray --11--");
        stateList = new ArrayList<>();

        //        System.err.println("param>>>>"+ADFUtils.getELValue("#{pageFlowScope.param}"));
        //        System.err.println("inClob>>>>"+ADFUtils.getELValue("#{pageFlowScope.inClob}"));
        try {
            String inClob =
                ADFUtils.getELValue("#{pageFlowScope.inClob eq null}")
                                    .toString()
                                    .equalsIgnoreCase("true") ? "" :
                ADFUtils.getELValue("#{pageFlowScope.inClob}").toString();
            String query =
                "{\n" +
                "  \"query\": \"query RunMaster($pId: Int!, $jsonVals: String!) { runMasterFunc(pId: $pId, jsonVals: $jsonVals) }\",\n" +
                "  \"variables\": {\n" + "    \"pId\": " + ADFUtils.getELValue("#{pageFlowScope.param}").toString() +
                ",\n" + "    \"jsonVals\": \"" + inClob + "\"\n" + "  }\n" + "}";
            System.err.println("query >> "+ query);

            URL url = new URL("http://localhost:4000/graphql/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);
            
            
            // Write the request body in UTF-8
            OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream(), "UTF-8");
            writer.write(query); // Make sure query is valid JSON with Arabic characters
            writer.flush();
            writer.close();

            // Read the response in UTF-8
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            System.out.println("Response: " + response.toString());

            JSONObject jsonResponse = new JSONObject(response.toString());
            //System.err.println("runMasterFunc >>> " + jsonResponse.getJSONObject("data").getString("runMasterFunc"));
            String jsonArray = null;
            
//            System.err.println("data ---- 0 ---- " + jsonResponse.has("data"));
//            System.err.println("data ---- 1 ---- " + jsonResponse.getJSONObject("data") != null);
//            System.err.println("data ---- 2 ---- " + jsonResponse.getJSONObject("data").has("runMasterFunc"));
            
            if (jsonResponse.getJSONObject("data") != null && jsonResponse.getJSONObject("data").has("runMasterFunc") &&
                (jsonResponse.getJSONObject("data").get("runMasterFunc") instanceof String)) {
                jsonArray = jsonResponse.getJSONObject("data").getString("runMasterFunc");
 
                JSONArray recordsArray = new JSONArray(jsonArray);
                this.jsonArray = new JSONArray(jsonArray);
                setJsonArray(recordsArray);

                this.elements = fetchElementsFromApi();
                this.elements.sort(Comparator.comparingInt(SearchElement::getElementSeq));
 
            }


        } catch (Exception e) {
            e.printStackTrace();

        }
    }
    
    public void fetchJsonSearchArrayOLD() {
        System.err.println("---- fetchJsonSearchArray --11--");
        stateList = new ArrayList<>();

        //        System.err.println("param>>>>"+ADFUtils.getELValue("#{pageFlowScope.param}"));
        //        System.err.println("inClob>>>>"+ADFUtils.getELValue("#{pageFlowScope.inClob}"));
        try {
            String inClob =
                ADFUtils.getELValue("#{pageFlowScope.inClob eq null}")
                                    .toString()
                                    .equalsIgnoreCase("true") ? "" :
                ADFUtils.getELValue("#{pageFlowScope.inClob}").toString();
            String query =
                "{\n" +
                "  \"query\": \"query RunMaster($pId: Int!, $jsonVals: String!) { runMasterFunc(pId: $pId, jsonVals: $jsonVals) }\",\n" +
                "  \"variables\": {\n" + "    \"pId\": " + ADFUtils.getELValue("#{pageFlowScope.param}").toString() +
                ",\n" + "    \"jsonVals\": \"" + inClob + "\"\n" + "  }\n" + "}";
            System.err.println("query >> "+ query);

            //System.err.println(query);
            URL url = new URL("http://localhost:4000/graphql/");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
    //            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            conn.setDoOutput(true);
    //            conn.getOutputStream().write(query.getBytes());
            conn.getOutputStream().write(query.getBytes("UTF-8"));
    
            

            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String response = br.readLine();
            br.close();

            System.err.println("response ---- " + response);

            JSONObject jsonResponse = new JSONObject(response);
            String jsonArray = null;
            if (jsonResponse.getJSONObject("data") != null && jsonResponse.getJSONObject("data").has("runMasterFunc") &&
                (jsonResponse.getJSONObject("data").get("runMasterFunc") instanceof String)) {
                jsonArray = jsonResponse.getJSONObject("data").getString("runMasterFunc");
                //            System.out.println("jsonArray >>>>>"+jsonArray);


                JSONArray recordsArray = new JSONArray(jsonArray);
                this.jsonArray = new JSONArray(jsonArray);
                setJsonArray(recordsArray);

                this.elements = fetchElementsFromApi();
                //                System.err.println(">>> elements size: " + elements.size());

                this.elements.sort(Comparator.comparingInt(SearchElement::getElementSeq));

                //            System.err.println(">>> fetchJsonArray CALLED <<<");
                //            System.err.println(">>> stateList size: " + stateList.size());
                //            int i=0;
                //                for (Map<String, Object> item : stateList) {
                //                    System.out.println("---- State Item ----" + i++);
                //                    for (Map.Entry<String, Object> entry : item.entrySet()) {
                //                        System.out.println(entry.getKey() + ": " + entry.getValue());
                //                    }
                //                }
            }


        } catch (Exception e) {
            e.printStackTrace();

        }
    }
    //'{"P_PARAM1":"2/3/2024","P_PARAM2":"7","P_PARAM5":"8","P_PARAM6":"8"}'
    public void lsnrAction(ValueChangeEvent valueChangeEvent) {
        // Add event code here...
        valueChangeEvent.getComponent().processUpdates(FacesContext.getCurrentInstance());

        List<SearchElement> elementList = new ArrayList<>();
        String str = "";
        int j = 0;
        for (int i = 0; i < this.jsonArray.length(); i++) {
            JSONObject obj = this.jsonArray.getJSONObject(i);
            SearchElement element = new SearchElement();
//            System.err.println("ELEMENT_NAME --1-- " + obj.optString("ELEMENT_NAME"));
//            System.err.println("ELEMENT_NAME --2-- " +
//                               ADFUtils.evaluateEL("#{pageFlowScope." + obj.optString("ELEMENT_NAME") + "}"));
            if (ADFUtils.evaluateEL("#{pageFlowScope." + obj.optString("ELEMENT_NAME") + "}") != null)
                if (j == 0)
                {j = 1;
                    str =
                        "{\\\"" + obj.optString("ELEMENT_NAME") + "\\\":\\\"" +
                        ADFUtils.evaluateEL("#{pageFlowScope." + obj.optString("ELEMENT_NAME") + "}").toString() +"\\\"";
                } else
                    str =
                        str + ",\\\"" + obj.optString("ELEMENT_NAME") + "\\\":\\\"" +
                        ADFUtils.evaluateEL("#{pageFlowScope." + obj.optString("ELEMENT_NAME") + "}").toString() +"\\\"";
        }
        str = str + "}";

        System.err.println("str ---- " + str);
        
        ADFUtils.setEL("#{pageFlowScope.inClob}",str);
        fetchJsonSearchArray();
        
    }

    public void setJson() {
        // Add event code here...
       //System.err.print(ADFUtils.evaluateEL("#{pageFlowScope.jscon}").toString().length()); 
       System.err.print(">>>>>>>>>>>>");
        FacesContext facesContext = FacesContext.getCurrentInstance();

        // Get the ExtendedRenderKitService to execute JavaScript on client
        ExtendedRenderKitService service =
            Service.getRenderKitService(facesContext, ExtendedRenderKitService.class);

        // Queue the JavaScript function for execution on the client
            //service.addScript(facesContext, "sendJsonToIframe();");
            service.addScript(facesContext, "setTimeout(function(){sendJsonToIframe();}, 300);");
            
//               service.addScript(facesContext, "printFromHiddenInput();");

        System.out.println("➡️ Java triggered onFragmentLoad() on client side");
        } 
    
    /*
     * printFromPageFlowScope();
          printFromHiddenInput();
     * 
     */

    public void onJsonUpdatedFromClient(ClientEvent clientEvent) {
        String updatedJson = (String) clientEvent.getParameters().get("json");
        System.out.println("📥 Received JSON from iframe: " + updatedJson);
        ADFContext.getCurrent().getPageFlowScope().put("jscon", updatedJson);
    }
    public static class ProdState {
        private String id;
        private String code;
        private String description;

        public ProdState(String id, String code, String description) {
            this.id = id;
            this.code = code;
            this.description = description;
        }

        public String getId() {
            return id;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    public static class State {
        private String codeState;
        private String nextState;

        public State(String codeState, String nextState) {
            this.codeState = codeState;
            this.nextState = nextState;
        }

        public String getCodeState() {
            return codeState;
        }

        public String getNextState() {
            return nextState;
        }
    }


    public void setJsonArray(JSONArray jsonArray) {
        stateList.clear(); // Clear if previously filled

        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject jsonObject = jsonArray.getJSONObject(i);
            Map<String, Object> map = new HashMap<>();
            Iterator<String> keys = jsonObject.keys();

            while (keys.hasNext()) {
                String key = keys.next();
                //                System.err.print("key ---- " +key);
                Object value = jsonObject.get(key);
                //                System.err.println("---- value ---- " +value);

                map.put(key, value);
            }

            stateList.add(map);
        }
        this.i = stateList.size();
        //        System.err.println("this.i  ---- " + this.i );
    }

    public List<SearchElement> fetchElementsFromApi() {
//        System.err.println("----  fetchElementsFromApi ---- ");
        List<SearchElement> elementList = new ArrayList<>();

        for (int i = 0; i < this.jsonArray.length(); i++) {
            JSONObject obj = this.jsonArray.getJSONObject(i);
            SearchElement element = new SearchElement();

            element.setElementName(obj.optString("ELEMENT_NAME"));
//            System.err.println("ELEMENT_NAME ---- " + obj.optString("ELEMENT_NAME"));
            element.setElementType(obj.optInt("ELEMENT_TYPE"));
            element.setElementSeq(obj.optInt("ELEMENT_SEQ"));
            element.setValOf(obj.optString("VALOF"));
            element.setDependOn(obj.optString("DEPEND_ON"));

            //            System.err.println("<<<< JSON_LIST 1 >>>>> " + obj.get("JSON_LIST"));

            List<SelectItem> items = new ArrayList<>();
            if (obj.has("JSON_LIST") && obj.get("JSON_LIST") instanceof String) {
//                System.err.println("<<<< JSON_LIST 2 >>>>> ");
                try {
                    JSONArray listArray = new JSONArray(obj.getString("JSON_LIST")); // obj.getJSONArray("JSON_LIST");
                    for (int j = 0; j < listArray.length(); j++) {
                        JSONObject listItem = listArray.getJSONObject(j);
                        String value = listItem.optString("VALUE_OF");
//                        System.err.print("value ---- " + fixEncoding(value));
//                        System.out.println(Arrays.toString(value.getBytes("UTF-8"))); // should match Postman UTF-8 bytes


                        String label = listItem.has("DESC_OF") ? listItem.optString("DESC_OF") : value;
//                        System.err.println("label --1-- " + label);
//                        System.err.println("label --2-- " + label.getBytes("UTF-8"));
//                        System.out.println(Arrays.toString(label.getBytes("UTF-8"))); // should match Postman UTF-8 bytes

                        items.add(new SelectItem(value, label));
                    }
                } catch (Exception e) {
                }

            }

            element.setJsonList(items);
            elementList.add(element);
        }

        // Sort by ELEMENT_SEQ
        elementList.sort(Comparator.comparingInt(SearchElement::getElementSeq));
        return elementList;
    }


    public void selectButton(ActionEvent actionEvent) {
        RichCommandButton btn = (RichCommandButton) actionEvent.getComponent();
        String btnId = btn.getId().replace("btn", ""); // assuming ID format is btn<ID>
        //        System.err.println("Selected button: " + btnId);
        selectedId = btnId;
    }


    private String fixEncoding(String input) {
        if (input == null)
            return null;
        try {
            byte[] bytes = input.getBytes("ISO-8859-1");
            return new String(bytes, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return input;
        }
    }
    
    public List<SelectItem> getDepartmentList() {
           List<SelectItem> list = new ArrayList<>();

           try {
               URL url = new URL("http://localhost:4000/graphql");
               HttpURLConnection conn = (HttpURLConnection) url.openConnection();
               conn.setRequestMethod("GET");

               BufferedReader br = new BufferedReader(
                       new InputStreamReader((conn.getInputStream())));

               String output;
               StringBuilder json = new StringBuilder();
               while ((output = br.readLine()) != null) {
                   json.append(output);
               }

               JSONArray arr = new JSONArray(json.toString());

               for (int i = 0; i < arr.length(); i++) {
                   JSONObject obj = arr.getJSONObject(i);

                   String id = obj.get("id").toString();
                   String desc = obj.get("description").toString();

                   list.add(new SelectItem(id, desc));
               }

               conn.disconnect();
           } catch (Exception e) {
               e.printStackTrace();
           }

           return list;
       } 
    
    public void setStateVal(Set StateVal) {
        this.StateVal = StateVal;

        // If Set is empty → store null in ADF attribute
        if (StateVal == null || StateVal.isEmpty()) {
            ADFUtils.setBoundAttributeValue("StateId", null);
            return;
        }

        // Convert Set → comma-separated string
        StringBuilder sb = new StringBuilder();
        for (Object obj : StateVal) {
            if (sb.length() > 0) sb.append(",");
            sb.append(String.valueOf(obj));
        }

        String jobStr = sb.toString();
        System.err.println("StateId ---- " + jobStr);

        // Write into ADF attribute (Number)
        try {
            ADFUtils.setBoundAttributeValue("StateId", new BigDecimal(jobStr));
           // ADFUtils.setBoundAttributeValue("JobId", new oracle.jbo.domain.Number(jobStr));

        } catch (Exception e) {
            ADFUtils.setBoundAttributeValue("StateId", null);
        }
    }
    
    
  

     
    
    public Set getStateVal() {
        Set<String> result = new HashSet<>();

        Object val = ADFUtils.getBoundAttributeValue("StateId");

        if (val != null) {
            String str = val.toString().trim();

            // Remove brackets if ADF returns [10,20]
            str = str.replace("[", "").replace("]", "");

            for (String part : str.split(",")) {
                if (!part.trim().isEmpty()) {
                    result.add(part.trim());
                }
            }
        }

        this.StateVal = result;

        return StateVal;
    }
    
    
    public Set getStateIdSet() {
            // Get the current value from ADF bindings and wrap it in a Set
            AttributeBinding attr = (AttributeBinding) BindingContext.getCurrent()
                .getCurrentBindingsEntry().get("StateId");  // Matches the id in pageDef
            Object val = attr != null ? attr.getInputValue() : null;
            return val != null ? new HashSet<>(Arrays.asList(val)) : new HashSet<>();
        }

        public void setStateIdSet(Set newValue) {
            // Extract the single value from the Set and set it in ADF bindings
            AttributeBinding attr = (AttributeBinding) BindingContext.getCurrent()
                .getCurrentBindingsEntry().get("StateId");
            if (attr != null) {
                if (newValue != null && !newValue.isEmpty()) {
                    attr.setInputValue(newValue.iterator().next());
                } else {
                    attr.setInputValue(null);
                }
            }
        }

     
}
