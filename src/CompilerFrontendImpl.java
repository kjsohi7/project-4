public class CompilerFrontendImpl extends CompilerFrontend {

    public CompilerFrontendImpl() {
        super();
    }

    public CompilerFrontendImpl(boolean debug_) {
        super(debug_);
    }

    @Override
    protected void init_lexer() {
        // Create a new lexer
        LexerImpl lexer = new LexerImpl();

        // ---------- NUM ----------
        // NUM: [0-9]*\.[0-9]+
        AutomatonImpl num = new AutomatonImpl();
        // States 0=start, 1=digits_before_dot, 2=dot_seen, 3=digits_after_dot (accept)
        num.addState(0, true, false);
        num.addState(1, false, false);
        num.addState(2, false, false);
        num.addState(3, false, true);

        // digits before the dot (optional, so [0-9]*)
        for (char c = '0'; c <= '9'; c++) {
            num.addTransition(0, c, 0); // stay in 0 for digits
            num.addTransition(0, c, 1); // optionally go to 1
            num.addTransition(1, c, 1);
        }
        // dot
        num.addTransition(0, '.', 2);
        num.addTransition(1, '.', 2);
        // digits after dot (must be at least one)
        for (char c = '0'; c <= '9'; c++) {
            num.addTransition(2, c, 3);
            num.addTransition(3, c, 3);
        }

        lexer.add_automaton(TokenType.NUM, num);

        // ---------- PLUS ----------
        AutomatonImpl plus = new AutomatonImpl();
        plus.addState(0, true, false);
        plus.addState(1, false, true);
        plus.addTransition(0, '+', 1);
        lexer.add_automaton(TokenType.PLUS, plus);

        // ---------- MINUS ----------
        AutomatonImpl minus = new AutomatonImpl();
        minus.addState(0, true, false);
        minus.addState(1, false, true);
        minus.addTransition(0, '-', 1);
        lexer.add_automaton(TokenType.MINUS, minus);

        // ---------- TIMES ----------
        AutomatonImpl times = new AutomatonImpl();
        times.addState(0, true, false);
        times.addState(1, false, true);
        times.addTransition(0, '*', 1);
        lexer.add_automaton(TokenType.TIMES, times);

        // ---------- DIV ----------
        AutomatonImpl div = new AutomatonImpl();
        div.addState(0, true, false);
        div.addState(1, false, true);
        div.addTransition(0, '/', 1);
        lexer.add_automaton(TokenType.DIV, div);

        // ---------- LPAREN ----------
        AutomatonImpl lparen = new AutomatonImpl();
        lparen.addState(0, true, false);
        lparen.addState(1, false, true);
        lparen.addTransition(0, '(', 1);
        lexer.add_automaton(TokenType.LPAREN, lparen);

        // ---------- RPAREN ----------
        AutomatonImpl rparen = new AutomatonImpl();
        rparen.addState(0, true, false);
        rparen.addState(1, false, true);
        rparen.addTransition(0, ')', 1);
        lexer.add_automaton(TokenType.RPAREN, rparen);

        // ---------- WHITE_SPACE ----------
        // WHITE_SPACE (' '|\n|\r|\t)*
        AutomatonImpl ws = new AutomatonImpl();
        ws.addState(0, true, true);
        ws.addTransition(0, ' ', 0);
        ws.addTransition(0, '\n', 0);
        ws.addTransition(0, '\r', 0);
        ws.addTransition(0, '\t', 0);
        lexer.add_automaton(TokenType.WHITE_SPACE, ws);

        // Assign lexer
        this.lex = lexer;
    }
}
