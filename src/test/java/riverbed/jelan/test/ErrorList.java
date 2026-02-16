package riverbed.jelan.test;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;

import riverbed.jelan.lexer.Lexer;
import riverbed.jelan.parser.ParseErrorListener;

public class ErrorList implements ParseErrorListener {
    private List<String> errors = new ArrayList<String>();
    
    public void error(String messageCode, String defaultMessage, Lexer lexer, Object... parameters) {
        Object[] params = new Object[parameters.length + 2];
        System.arraycopy(parameters, 0, params, 2, parameters.length);
        params[0] = lexer.currentToken();
        params[1] = lexer.currentLocation();
        errors.add(MessageFormat.format(defaultMessage, params));
    }
    public int count() {
        return errors.size();
    }
    public String get(int i) {
        return errors.get(i);
    }
    @Override
    public void error(String text, Lexer lexer) {
        errors.add(text + ", scanning " + lexer.currentToken() + " at " + lexer.currentLocation());
    }
}