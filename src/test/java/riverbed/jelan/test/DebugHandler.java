package riverbed.jelan.test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SortedMap;
import java.util.Stack;
import java.util.TreeMap;
import java.util.Map.Entry;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import riverbed.jelan.lexer.Token;
import riverbed.jelan.parser.softparser.StackHandler;

public class DebugHandler extends StackHandler {

    /** Destination for all log output */
    static final Log log = LogFactory.getLog(DebugHandler.class);

    private List<String> contextList = new ArrayList<String>();
    private Stack<Integer> stack = new Stack<Integer>();
    private int current;

    @Override
    public void startCall(Object marker) {
        log.debug("Start rule " + marker);
        stack.push(contextList.size());
        contextList.add("");
        super.startCall(marker);
    }
    
    @Override
    public void endCall(Object marker, boolean matched) {
        current = stack.pop();
        log.debug("End rule " + marker + " (" + current + ")");
        super.endCall(marker, matched);
    }

    public int size() {
        return contextList.size();
    }

    public String get(int i) {
        return contextList.get(i);
    }

    public void handle(Object marker, Map<Object, Token> context) {
        SortedMap<Object, Token> sorted = new TreeMap<Object, Token>(context);
        StringBuffer sb = new StringBuffer();
        sb.append(marker).append(": ");
        stringContext(sorted, sb);
        contextList.set(current, sb.toString());
        log.debug(sb.toString());
    }

    private void stringContext(Map<Object, Token> context, StringBuffer sb) {
        Set<Entry<Object, Token>> entrySet = context.entrySet();
        String separator = "";
        for ( Entry<Object, Token> entry : entrySet) {
            sb.append(separator)
                .append(entry.getKey()).append("=")
                .append(entry.getValue());
            separator = ",";
        }
    }

    public void finish() {
        StringBuffer sb = new StringBuffer("Finish: ");
        stringContext(getCurrentContext(), sb);
        log.debug(sb.toString());
    }

    public void start() {
        log.debug("Start");
    }
    
}