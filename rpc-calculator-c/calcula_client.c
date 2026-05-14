#include <stdio.h>
#include "calcula.h"

int add(CLIENT *clnt, int x, int y) {
    operandos ops;
    int *result;

    ops.x = x;
    ops.y = y;

    result = add_100(&ops, clnt);
    if (result == NULL) {
        fprintf(stderr, "Problema na chamada RPC\n");
        exit(0);
    }
    return (*result);
}

int sub(CLIENT *clnt, int x, int y) {
    operandos ops;
    int *result;

    ops.x = x;
    ops.y = y;

    result = sub_100(&ops, clnt);
    if (result == NULL) {
        fprintf(stderr, "Problema na chamada RPC\n");
        exit(0);
    }
    return (*result);
}

int mult(CLIENT *clnt, int x, int y) {
    operandos ops;
    int *result;

    ops.x = x;
    ops.y = y;

    result = mult_100(&ops, clnt);
    if (result == NULL) {
        fprintf(stderr, "Problema na chamada RPC\n");
        exit(0);
    }
    return (*result);
}

int div_rpc(CLIENT *clnt, int x, int y) {
    operandos ops;
    int *result;

    ops.x = x;
    ops.y = y;

    result = div_rpc_100(&ops, clnt);
    if (result == NULL) {
        fprintf(stderr, "Problema na chamada RPC\n");
        exit(0);
    }
    return (*result);
}

int main(int argc, char *argv[]) {
    CLIENT *clnt;
    int x, y;

    if (argc != 4) {
        fprintf(stderr, "Uso: %s hostname num1 num2\n", argv[0]);
        exit(0);
    }

    // Tenta conectar via TCP primeiro
    clnt = clnt_create(argv[1], CALC_PROG, VERSAO, "tcp");
    if (clnt == (CLIENT *)NULL) {
        fprintf(stderr, "Erro ao conectar via TCP. Tentando UDP...\n");
        
        // Se falhar, tenta via UDP
        clnt = clnt_create(argv[1], CALC_PROG, VERSAO, "udp");
        if (clnt == (CLIENT *)NULL) {
            clnt_pcreateerror(argv[1]);
            exit(1);
        }
    }

    x = atoi(argv[2]);
    y = atoi(argv[3]);

    printf("%d + %d = %d\n", x, y, add(clnt, x, y));
    printf("%d - %d = %d\n", x, y, sub(clnt, x, y));
    printf("%d * %d = %d\n", x, y, mult(clnt, x, y));
    printf("%d / %d = %d\n", x, y, div_rpc(clnt, x, y));

    return 0;
}