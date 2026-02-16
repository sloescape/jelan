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

import riverbed.jelan.parser.Parser;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.RuleVisitor;


/**
 * Choose one rule from a list of alternates.
 */

public class ChoiceRule extends AbstractRule {

    private Rule[] rules;

    public ChoiceRule() {
        super("choice");
    }

    public ChoiceRule(String name) {
        super(name);
    }

    public ChoiceRule(Rule... rules) {
        super("choice");
        if (rules == null || rules.length < 1)
            throw new RuntimeException("At least one rule required");
        this.rules = rules;
    }

    public ChoiceRule(String name, Rule... rules) {
        super(name);
        if (rules == null || rules.length < 1)
            throw new RuntimeException("At least one rule required");
        this.rules = rules;
    }

    public void choice(Rule... rules) {
        if (rules == null || rules.length < 1)
            throw new RuntimeException("At least one rule required");
        if (this.rules != null)
            throw new RuntimeException("Choice rule already specified");
        this.rules = rules;
    }

    public Match matches(Parser parser) {
        boolean emptySeen = false;
        for (Rule rule : rules) {
            Match match = matchRule(parser, rule);
            if (match == Match.MATCHED || match == Match.FAILED)
                return match;
            if (match == Match.EMPTY) 
                emptySeen = true;
        }
        return emptySeen ? Match.EMPTY : Match.UNMATCHED;
    }

    public Match require(Parser parser) {
        Match match = matches(parser);
        if (!(match == Match.MATCHED | match == Match.EMPTY))
            parser.error("jelan.parseError.missingRequired", "{2} expected, scanning {0} at {1}", this);
        return match;
    }

    public void accept(RuleVisitor visitor) {
        visitor.visitChoiceRule(this);
    }

    public Rule getChildRule(int index) {
        return rules[index];
    }
    
    public int getRuleCount() {
        return rules.length;
    }

}
