package view;

 


import javax.el.ELContext;
import javax.el.ExpressionFactory;
import javax.el.MethodExpression;
import javax.faces.context.FacesContext;

public class ELUtils {

    /**
     * Invokes an EL method expression.
     *
     * @param expression  The EL expression (e.g., "#{bindings.SomeIterator.collectionModel.makeCurrent}")
     * @param returnType  The expected return type (null if void)
     * @param paramTypes  The parameter types (empty array if no params)
     * @param params      The parameters to pass (empty array if no params)
     * @return Object returned by the method, or null if void
     */
    public static Object invokeMethodExpression(String expression, Class<?> returnType, Class<?>[] paramTypes, Object[] params) {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        ELContext elContext = facesContext.getELContext();
        ExpressionFactory expressionFactory = facesContext.getApplication().getExpressionFactory();
        
        MethodExpression methodExpression = expressionFactory.createMethodExpression(elContext, expression, returnType, paramTypes);
        return methodExpression.invoke(elContext, params);
    }
}
