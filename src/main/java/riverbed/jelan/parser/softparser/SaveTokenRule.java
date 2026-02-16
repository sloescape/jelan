/* 
 *  Java Embedded Language Analyzer(JELAN)
 *
 *  Copyright (C) 2008 Steve Potter (steve@riverbed.demon.co.uk)
 *
 *  This file is part of the Java Embedded Language Analyzer(JELAN).
 *
 *  JELAN is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU Lesser General Public License as
 *  published by the Free Software Foundation, either version 3 of
 *  the License, or (at your option) any later version.
 *
 *  JELAN is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU Lesser General Public
 *  License along with JELAN.  If not, see <http://www.gnu.org/licenses/>.
 */
package riverbed.jelan.parser.softparser;

import riverbed.jelan.lexer.Token;
import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.RuleVisitor;

/**
 *  A rule to pass the the first token of the child rule to the parser listener with an
 *  identifying name if the rule matches.  Used to capture interesting tokens for use
 *  by the parse listener. 
 */
public class SaveTokenRule extends AbstractRule {
    private Object key;
    private Rule rule;
    
    public SaveTokenRule(Object key, Rule rule) {
        super("save " + key);
        this.key = key;
        this.rule = rule;
    }
    
    public Match matches(Parser parser) {
        Token current = parser.currentToken();
        int location = parser.currentLocation();
        Match match = rule.matches(parser);
        if (match == Match.MATCHED) {
            ((ParseHandler)parser.getHandler()).saveToken(key, current, location);
        }
        return match;
    }

    public Match require(Parser parser) {
        Token current = parser.currentToken();
        int location = parser.currentLocation() - current.getText().length();
        Match match = rule.require(parser);
        if (match == Match.MATCHED) {
            ((ParseHandler)parser.getHandler()).saveToken(key, current, location);
        }
        return match;
    }
    
    public String toString() {
        String keyText = String.valueOf(key);
        return  keyText.isEmpty() ? "save" : "save " + key;
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitSaveTokenRule(this);
    }

    public Rule getChildRule() {
        return rule;
    }

    public Object getKey() {
        return key;
    }

}
