public class ParserImpl extends Parser {

    @Override
    public Expr do_parse() throws Exception {
        Expr result = parseT();

        // Ensure no tokens remain at the end (should consume everything)
        if (tokens != null && tokens.elem != null) {
            throw new Exception("Extra tokens after expression");
        }

        return result;
    }

    // T -> F AddOp T | F
    private Expr parseT() throws Exception {
        Expr left = parseF();

        // Handle + and - with right recursion (not left-recursive)
        if (peek(TokenType.PLUS, 0) || peek(TokenType.MINUS, 0)) {
            Token op = parseAddOp();
            Expr right = parseT(); // recursive call for right associativity
            if (op.ty == TokenType.PLUS) {
                return new PlusExpr(left, right);
            } else {
                return new MinusExpr(left, right);
            }
        }

        return left;
    }

    // F -> Lit MulOp F | Lit
    private Expr parseF() throws Exception {
        Expr left = parseLit();

        if (peek(TokenType.TIMES, 0) || peek(TokenType.DIV, 0)) {
            Token op = parseMulOp();
            Expr right = parseF(); // recursive for right associativity
            if (op.ty == TokenType.TIMES) {
                return new TimesExpr(left, right);
            } else {
                return new DivExpr(left, right);
            }
        }

        return left;
    }

    // Lit -> NUM | LPAREN T RPAREN
    private Expr parseLit() throws Exception {
        if (peek(TokenType.NUM, 0)) {
            Token numTok = consume(TokenType.NUM);
            return new FloatExpr(Float.parseFloat(numTok.lexeme));
        } else if (peek(TokenType.LPAREN, 0)) {
            consume(TokenType.LPAREN);
            Expr inner = parseT();
            consume(TokenType.RPAREN);
            return inner;
        } else {
            throw new Exception("Expected NUM or '('");
        }
    }

    private Token parseAddOp() throws Exception {
        if (peek(TokenType.PLUS, 0)) return consume(TokenType.PLUS);
        if (peek(TokenType.MINUS, 0)) return consume(TokenType.MINUS);
        throw new Exception("Expected '+' or '-'");
    }

    private Token parseMulOp() throws Exception {
        if (peek(TokenType.TIMES, 0)) return consume(TokenType.TIMES);
        if (peek(TokenType.DIV, 0)) return consume(TokenType.DIV);
        throw new Exception("Expected '*' or '/'");
    }
}
