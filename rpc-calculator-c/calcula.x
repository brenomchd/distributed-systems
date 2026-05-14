struct operandos {
    int x;
    int y;
};

program CALC_PROG {
    version VERSAO {
        int ADD(operandos) = 1;
        int SUB(operandos) = 2;
        int MULT(operandos) = 3;
        int DIV_RPC(operandos) = 4;
    } = 100;
} = 55555555;