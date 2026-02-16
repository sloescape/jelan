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
package riverbed.jelan.test;

import java.util.List;

import riverbed.jelan.lexer.TokenFactory;
import riverbed.jelan.lexer.charset.CharSet;
import riverbed.jelan.lexer.charset.CharSetFactory;
import riverbed.jelan.lexer.softlexer.Lex;
import riverbed.jelan.lexer.softlexer.LexGrammar;
import riverbed.jelan.parser.GrammarException;
import riverbed.jelan.parser.Rule;
import riverbed.jelan.parser.softparser.ChoiceRule;
import riverbed.jelan.parser.softparser.ParseGrammar;
import riverbed.jelan.parser.softparser.SeqRule;
import riverbed.jelan.parser.standardtokens.DoubleNumberToken;
import riverbed.jelan.parser.standardtokens.FloatNumberToken;
import riverbed.jelan.parser.standardtokens.IdentifierToken;
import riverbed.jelan.parser.standardtokens.IntNumberToken;
import riverbed.jelan.parser.standardtokens.KeywordFactory;
import riverbed.jelan.parser.standardtokens.KeywordToken;
import riverbed.jelan.parser.standardtokens.LongNumberToken;
import riverbed.jelan.parser.standardtokens.SpecialToken;
import riverbed.jelan.parser.standardtokens.StringToken;
import static riverbed.jelan.lexer.softlexer.LexMethods.*;
import static riverbed.jelan.parser.softparser.RuleMethods.*;

/**
 * The class constructs a grammar that approximates Hibernate HQL for use in
 * testing.  It is based on the ANTLR BNF grammar for the language.
 */
public class HqlGrammar {

    public static final KeywordToken 
        // -- HQL Keyword tokens --
        ALL        = new KeywordToken("all"),
        ANY        = new KeywordToken("any"),
        AND        = new KeywordToken("and"),
        AS         = new KeywordToken("as"),
        ASC        = new KeywordToken("asc"),
        ASCENDING  = new KeywordToken("ascending"),
        AVG        = new KeywordToken("avg"),
        BETWEEN    = new KeywordToken("between"),
        BY         = new KeywordToken("by"),
        CLASS      = new KeywordToken("class"),
        COUNT      = new KeywordToken("count"),
        DELETE     = new KeywordToken("delete"),
        DESC       = new KeywordToken("desc"),
        DESCENDING = new KeywordToken("descending"),
        DISTINCT   = new KeywordToken("distinct"),
        ELEMENTS   = new KeywordToken("elements"),
        ESCAPE     = new KeywordToken("escape"),
        EXISTS     = new KeywordToken("exists"),
        FALSE      = new KeywordToken("false"),
        FETCH      = new KeywordToken("fetch"),
        FROM       = new KeywordToken("from"),
        FULL       = new KeywordToken("full"),
        GROUP      = new KeywordToken("group"),
        HAVING     = new KeywordToken("having"),
        IN         = new KeywordToken("in"),
        INDICES    = new KeywordToken("indices"),
        INNER      = new KeywordToken("inner"),
        INSERT     = new KeywordToken("insert"),
        INTO       = new KeywordToken("into"),
        IS         = new KeywordToken("is"),
        JOIN       = new KeywordToken("join"),
        LEFT       = new KeywordToken("left"),
        LIKE       = new KeywordToken("like"),
        MAX        = new KeywordToken("max"),
        MIN        = new KeywordToken("min"),
        NEW        = new KeywordToken("new"),
        NOT        = new KeywordToken("not"),
        NULL       = new KeywordToken("null"),
        OR         = new KeywordToken("or"),
        ORDER      = new KeywordToken("order"),
        OUTER      = new KeywordToken("outer"),
        PROPERTIES = new KeywordToken("properties"),
        RIGHT      = new KeywordToken("right"),
        SELECT     = new KeywordToken("select"),
        SET        = new KeywordToken("set"),
        SOME       = new KeywordToken("some"),
        SUM        = new KeywordToken("sum"),
        TRUE       = new KeywordToken("true"),
        UNION      = new KeywordToken("union"),
        UPDATE     = new KeywordToken("update"),
        VERSIONED  = new KeywordToken("versioned"),
        WHERE      = new KeywordToken("where"),

        // -- SQL tokens --
        // These aren't part of HQL, but the SQL fragment parser uses the HQL lexer, so they need to be declared here.
        CASE       = new KeywordToken("case"),
        END        = new KeywordToken("end"),
        ELSE       = new KeywordToken("else"),
        THEN       = new KeywordToken("then"),
        WHEN       = new KeywordToken("when"),
        ON         = new KeywordToken("on"),
        WITH       = new KeywordToken("with"),

        // -- EJBQL tokens --
        BOTH            = new KeywordToken("both"),
        EMPTY           = new KeywordToken("empty"),
        LEADING         = new KeywordToken("leading"),
        MEMBER          = new KeywordToken("member"),
        OBJECT          = new KeywordToken("object"),
        OF              = new KeywordToken("of"),
        TRAILING        = new KeywordToken("trailing");
    
    private static KeywordToken[] keywords = {
        ALL, ANY, AND, AS, ASC, ASCENDING, AVG, BETWEEN, BY, CLASS, COUNT,
        DELETE, DESC, DESCENDING, DISTINCT, ELEMENTS, ESCAPE, EXISTS,
        FALSE, FETCH, FROM, FULL, GROUP, HAVING, IN, INDICES, INNER, INSERT,
        INTO, IS, JOIN, LEFT, LIKE, MAX, MIN, NEW, NOT, NULL, OR, ORDER,
        OUTER, PROPERTIES, RIGHT, SELECT, SET , SOME, SUM, TRUE, UNION,
        UPDATE, VERSIONED, WHERE, 
        CASE, END, ELSE, THEN, WHEN, ON, WITH,
        BOTH, EMPTY, LEADING, MEMBER, OBJECT, OF, TRAILING};

    public static final SpecialToken
        EQ              = new SpecialToken("="),
        COMMA           = new SpecialToken(","),
        DOT             = new SpecialToken("."),
        OPEN            = new SpecialToken("("),
        CLOSE           = new SpecialToken(")"),
        OPEN_BRACKET    = new SpecialToken("["),
        CLOSE_BRACKET   = new SpecialToken("]"),
        CONCAT          = new SpecialToken("||"),
        PLUS            = new SpecialToken("+"),
        MINUS           = new SpecialToken("-"),
        STAR            = new SpecialToken("*"),
        DIV             = new SpecialToken("/"),
        COLON           = new SpecialToken(":"),
        PARAM           = new SpecialToken("?"),
        LT              = new SpecialToken("<"),
        GT              = new SpecialToken(">"),
        SQL_NE          = new SpecialToken("<>"),
        NE_V1           = new SpecialToken("!="), 
        NE_V2           = new SpecialToken("^="),
        LE              = new SpecialToken("<="),
        GE              = new SpecialToken(">=");

    private static final LexGrammar lexGrammar;
    
    public static LexGrammar getLexGrammar() {
        return lexGrammar;
    }
    
    static {
        TokenFactory keywordOrIdFactory = KeywordFactory.keywordOrIdentifier(keywords);
        CharSetFactory csf = new CharSetFactory();
        CharSet idStartChar = csf.createCharSet("idStartLetter").addRange('a','z').addRange('A','Z')
                .add('_').add('$').addRange('\u0080', '\ufffe');
        CharSet idOtherChar = csf.createCharSet("idLetter").add(idStartChar).addRange('0','9');
        CharSet digit = csf.createCharSet("digit").addRange('0','9');
        CharSet hexDigit = csf.createCharSet("hexDigit").addRange('0','9').addRange('a','f').addRange('A','F');
        CharSet octalDigit = csf.createCharSet("octal").addRange('0','7');
        CharSet nonZeroDigit = csf.createCharSet("nonZeroDigit").addRange('1','9');
        CharSet simpleWhiteSpace = csf.createCharSet("whitespace").add(' ').add('\t').add('\n');
        
        Lex stringPart = seq(aChar('\''),repeat(notChar('\'')),aChar('\''));
        Lex quotedString = make(repeat(stringPart,1),StringToken.FACTORY);      
        Lex whiteSpace = choice(aChar(simpleWhiteSpace),seq(aChar('\r'),opt(aChar('\n'))));
        Lex exponent = choice(aChar('e'),aChar('E'));
        Lex sign = choice(aChar('+'),aChar('-'));
        Lex floatSuffix = choice(
                make(choice(aChar('f'),aChar('F')),FloatNumberToken.FACTORY),
                choice(aChar('d'),aChar('D')));
        Lex exponentPart = seq(exponent,opt(sign), repeat(aChar(digit),1));
        Lex fractSuffix = seq(repeat(aChar(digit),1),opt(exponentPart),opt(floatSuffix));
        Lex fraction = seq(aChar('.'),opt(fractSuffix));
        Lex hex = make(seq(aChar('x'),repeat(aChar(hexDigit),1)),LongNumberToken.FACTORY);
        Lex octal = make(repeat(aChar(octalDigit),1),LongNumberToken.FACTORY);
        Lex longSuffix = make(choice(aChar('l'),aChar('L')),LongNumberToken.FACTORY);
        Lex decimal = make(seq(aChar(nonZeroDigit),repeat(aChar(digit)),opt(choice(longSuffix,make(fraction,DoubleNumberToken.FACTORY)))),IntNumberToken.FACTORY);
        Lex zeroPrefix = make(seq(aChar('0'),opt(choice(hex,octal,fraction))),IntNumberToken.FACTORY);
        Lex number = choice(make(fraction,DOT), zeroPrefix, decimal);
        Lex identifier = make(seq(aChar(idStartChar), repeat(aChar(idOtherChar))), keywordOrIdFactory);
        Lex sqlNeq = make(aChar('>'), SQL_NE); 
        Lex geq = make(aChar('='), GE); 
        Lex leq = make(aChar('='), LE); 
        Lex lss = make(seq(aChar('<'),opt(choice(sqlNeq, leq))), LT);
        Lex gtr = make(seq(aChar('>'),opt(geq)), GT);

        lexGrammar = new LexGrammar(seq(repeat(whiteSpace),token(
            mapChoice(
                    identifier,
                    number,
                    quotedString,
                    make(aChar('='), EQ),
                    make(aChar(','), COMMA),
                    make(aChar('('), OPEN),
                    make(aChar(')'), CLOSE),
                    make(aChar('['), OPEN_BRACKET),
                    make(aChar(']'), CLOSE_BRACKET),
                    make(aChar('+'), PLUS),
                    make(aChar('-'), MINUS),
                    make(aChar('*'), STAR),
                    make(aChar('/'), DIV),
                    make(aChar(':'), COLON),
                    make(aChar('?'), PARAM),
                    lss,
                    gtr,
                    make(seq(aChar('!'),aChar('=')), NE_V1),
                    make(seq(aChar('^'),aChar('=')), NE_V2),
                    make(seq(aChar('|'),aChar('|')), CONCAT)
            ))));
    }
    
    private static ParseGrammar grammar;
    
    static {
        Rule identifier = IdentifierToken.TYPE_RULE;
        Rule intNumber = IntNumberToken.TYPE_RULE;
        Rule floatNumber = FloatNumberToken.TYPE_RULE;
        Rule longNumber = LongNumberToken.TYPE_RULE;
        Rule doubleNumber = DoubleNumberToken.TYPE_RULE;
        Rule keywordOrIdentifier = choice(tokenType(KeywordToken.class), tokenType(IdentifierToken.class));
        SeqRule logicalOrExpression = new SeqRule("logicalOrExpression"); // forward
        SeqRule union = new SeqRule("union"); // forward
        SeqRule additiveExpression = new SeqRule(); // forward
        SeqRule caseExpression = new SeqRule("caseExpression"); // forward
        
        Rule expression = logicalOrExpression;
        Rule pathTail = repeat(seq(DOT, identifier));
        Rule path = seq(identifier, pathTail);
        Rule constant = choice(intNumber, floatNumber, longNumber, doubleNumber,
                StringToken.TYPE_RULE, NULL, TRUE, FALSE, EMPTY);
        Rule exprList = seq(opt(choice(TRAILING,LEADING,BOTH)),
                opt(choice(seq(expression,opt(choice(repeat(seq(COMMA, expression),1),seq(FROM, expression),seq(AS, keywordOrIdentifier)))),
                seq(FROM, expression))));
        Rule subQuery = union;
        Rule collectionExpr = seq(choice(ELEMENTS,INDICES), OPEN, path, CLOSE);
        Rule compoundExpr = choice(collectionExpr, path, 
                seq(OPEN,choice(seq(expression, repeat(seq(COMMA, expression))), subQuery) ,CLOSE)); 
        Rule aggregate = choice(
                seq(choice(SUM,AVG,MAX,MIN),OPEN, additiveExpression, CLOSE),
                seq(COUNT,OPEN,choice(STAR,seq(opt(choice(DISTINCT,ALL)),choice(path,collectionExpr))),CLOSE));
        Rule identPrimary = choice(seq(identifier, 
                repeat(seq(DOT,choice(identifier, ELEMENTS, OBJECT ))),
                opt(seq(OPEN, exprList, CLOSE))),aggregate); 
        Rule vectorExpr = seq(COMMA, expression, repeat(seq(COMMA, expression)));
        Rule expressionOrVector = seq(expression,opt(vectorExpr)); 
        Rule primaryExpression =
            choice("primaryExpression", seq(identPrimary,opt(seq(DOT, CLASS))),
                    constant,
                    seq(COLON, identifier),
                    seq(OPEN,choice(expressionOrVector, subQuery),CLOSE),
                    seq(PARAM,opt(intNumber)));
        Rule atom = seq("atom", primaryExpression, 
                repeat(seq(DOT, identifier,opt(seq(OPEN,exprList,CLOSE)))));
        Rule quantifiedExpression = seq(choice(SOME, EXISTS, ALL, ANY),
                choice(identifier, collectionExpr, seq(OPEN, subQuery, CLOSE)));
        ChoiceRule unaryExpression = new ChoiceRule("unaryExpression");
        unaryExpression.choice(seq(MINUS,unaryExpression), seq(PLUS,unaryExpression), caseExpression,quantifiedExpression,atom);
        Rule multiplyExpression = seq("multiplyExpression", unaryExpression, repeat(seq(choice(STAR,DIV),unaryExpression)));
        additiveExpression.seq(multiplyExpression, repeat(seq(choice(PLUS,MINUS),multiplyExpression)));
        Rule concatenation = seq("concatenation", additiveExpression, 
                opt(seq(CONCAT,additiveExpression,repeat(seq(CONCAT, additiveExpression))))); 
        Rule betweenList = seq(concatenation, AND, concatenation);
        Rule inList = compoundExpr;  
        Rule likeEscape = seq(ESCAPE, concatenation);
        Rule relationalExpression = seq("relationalExpression",
                concatenation, choice(
                        repeat(seq(choice(LT, GT, LE, GE),additiveExpression)),
                        seq(opt(NOT),
                                choice(seq(IN, inList),
                                        
                                       seq(BETWEEN, betweenList),
                                       seq(LIKE, concatenation, opt(likeEscape)),
                                       seq(MEMBER, opt(OF), path)))));

        //        Rule NE = choice(NE_V1, NE_V2);
        Rule equalityExpression = seq("equalityExpression", relationalExpression,
                repeat(seq(tokenChoice("relationalOperator", EQ, IS, NE_V1, NE_V2, SQL_NE),relationalExpression)));
        ChoiceRule negatedExpression = new ChoiceRule();
        negatedExpression.choice(seq(NOT, negatedExpression), equalityExpression);
        Rule logicalAndExpression = seq("andExpression", negatedExpression, repeat(seq(AND, negatedExpression)));
        logicalOrExpression.seq(logicalAndExpression, repeat(seq(OR,logicalAndExpression)));  
        Rule logicalExpression = expression; 
        Rule whenClause = seq(WHEN, logicalExpression, THEN, unaryExpression);
        Rule elseClause = seq(ELSE, unaryExpression);
        Rule altWhenClause = seq(WHEN, unaryExpression, THEN, unaryExpression);
        caseExpression.seq(CASE, 
                choice(seq(repeat(whenClause,1), opt(elseClause)),
                       seq(unaryExpression, repeat(altWhenClause,1), opt(elseClause)))
                ,END);
        Rule aliasedExpression = seq(expression, opt(seq(AS, keywordOrIdentifier)));
        Rule selectedPropertiesList = seq(aliasedExpression, repeat(seq(COMMA, aliasedExpression)));
        Rule whereClause = seq(WHERE, logicalExpression);
        Rule havingClause = seq(HAVING, logicalExpression);
        Rule ascending = choice(ASC, ASCENDING);
        Rule descending = choice(DESC, DESCENDING);
        Rule ascendingOrDescending = choice(ascending, descending);
        Rule orderElement = seq(expression, opt(ascendingOrDescending));
        Rule orderByClause =  seq("orderBy", ORDER, BY, orderElement, repeat(seq(COMMA, orderElement)));
        Rule groupByClause = seq("groupBy", GROUP, BY, expression, repeat(seq(COMMA, expression )),opt(havingClause));
        Rule propertyFetch = seq(FETCH, ALL, PROPERTIES);
        Rule alias = identifier;
        Rule asAlias = choice(seq(AS, keywordOrIdentifier), IdentifierToken.TYPE_RULE);
        Rule inCollectionElementsDeclarationTail = seq(ELEMENTS, OPEN, path, CLOSE);
        Rule inCollectionDeclaration = seq(IN, OPEN, path, CLOSE, alias);
        Rule inClassDeclarationTail = seq(CLASS, path); 
        Rule fromClassOrOuterQueryPathTail = 
            seq(pathTail, opt(asAlias), opt(propertyFetch));
        
        Rule fromRange = choice("fromRange",
                inCollectionDeclaration, 
                seq(identifier, 
                    choice(
                        seq(IN, choice(inClassDeclarationTail, inCollectionElementsDeclarationTail)),
                        fromClassOrOuterQueryPathTail))); 
        
//      Modified to make LL(1)
//      Rule fromRange = choice("fromRange",
//                fromClassOrOuterQueryPath, 
//                inClassDeclaration, 
//                inCollectionDeclaration, 
//                inCollectionElementsDeclaration); 
        Rule withClause = seq(WITH, logicalExpression); 
        Rule joinType = opt("joinType", choice(seq(choice(LEFT, RIGHT),opt(OUTER)),FULL,INNER));
        Rule fromJoin = seq(joinType, JOIN, opt(FETCH),
                path, opt(asAlias),opt(propertyFetch),opt(withClause));
        Rule fromClause = seq("fromClause", FROM, fromRange, repeat("from",choice(fromJoin, seq(COMMA, fromRange))));
        Rule selectObject = seq(OBJECT, OPEN, identifier, CLOSE);
        Rule newExpression =  seq(NEW, path, OPEN);
        Rule selectClause = seq(SELECT,opt(DISTINCT),choice(selectedPropertiesList, newExpression, selectObject )); 
        Rule selectFrom = seq(opt(selectClause),opt(fromClause));
        Rule queryRule = seq("queryRule", selectFrom, opt(whereClause), opt(groupByClause), opt(orderByClause));   
        union.seq(queryRule, repeat(seq(UNION,queryRule)));
        Rule insertablePropertySpec = 
            seq(OPEN, primaryExpression,repeat(seq(COMMA, primaryExpression)), CLOSE);
        Rule intoClause = seq(INTO, path, insertablePropertySpec);
        Rule selectStatement = queryRule; 
        Rule insertStatement = seq(INSERT, intoClause, selectStatement);  
        Rule optionalFromTokenFromClause = seq(FROM, path,opt(alias));  
        Rule deleteStatement = seq(DELETE, optionalFromTokenFromClause, opt(whereClause));
        Rule newValue = concatenation;
        Rule stateField = path;
        Rule assignment = seq("assignment", stateField, EQ, newValue); 
        Rule setClause = seq("set",SET, assignment, repeat(seq(COMMA, assignment)));
        Rule updateStatement = seq("update", UPDATE, opt(VERSIONED),
                optionalFromTokenFromClause, setClause, opt(whereClause));
        Rule statement = choice("statement", updateStatement, deleteStatement ,selectStatement ,insertStatement);
        
        grammar = new ParseGrammar(seq("grammar", start(), statement, end()));
        List<String> errors = grammar.check();
        if (errors.size() > 0)
            throw new GrammarException(errors.size() + " errors in grammar starting with " + errors.get(0));
    }

    public static ParseGrammar getGrammar() {
        return grammar;
    }
}
