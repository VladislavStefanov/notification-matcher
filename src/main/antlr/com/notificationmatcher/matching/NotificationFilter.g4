grammar NotificationFilter;

// Parser rules

filter
    : or_expr EOF
    ;

or_expr
    : and_expr ( OR and_expr )*
    ;

and_expr
    : primary ( AND primary )*
    ;

primary
    : LPAREN or_expr RPAREN   # parenExpr
    | condition               # conditionExpr
    ;

condition
    : IDENTIFIER op value     # comparisonCondition
    | IDENTIFIER IN LPAREN value_list RPAREN  # inCondition
    ;

op
    : EQ
    | NEQ
    | NEQ2
    | GT
    | GTE
    | LT
    | LTE
    | CONTAINS
    ;

value
    : STRING    # stringValue
    | NUMBER    # numberValue
    ;

value_list
    : value ( COMMA value )*
    ;

// Lexer rules

AND         : [Aa][Nn][Dd] ;
OR          : [Oo][Rr] ;
IN          : [Ii][Nn] ;
CONTAINS    : [Cc][Oo][Nn][Tt][Aa][Ii][Nn][Ss] ;

EQ          : '=' ;
NEQ         : '!=' ;
NEQ2        : '<>' ;
GT          : '>' ;
GTE         : '>=' ;
LT          : '<' ;
LTE         : '<=' ;

LPAREN      : '(' ;
RPAREN      : ')' ;
COMMA       : ',' ;

STRING      : '\'' ( ~'\'' | '\'\'' )* '\'' ;
NUMBER      : '-'? [0-9]+ ( '.' [0-9]+ )? ;
IDENTIFIER  : [a-zA-Z_] [a-zA-Z0-9_]* ;

WS          : [ \t\r\n]+ -> skip ;
