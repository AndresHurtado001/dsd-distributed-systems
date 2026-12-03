#include <stdio.h>
#include <stdlib.h>
#include "calculadora.h"

void ejecutar_operacion_basica(CLIENT *clnt) {
    operacion op;
    int *resultado;
    char operador;

    printf("Ingrese el primer número: ");
    scanf("%d", &op.num1);
    printf("Ingrese el operador (+, -, x, /, %, ^): ");
    scanf(" %c", &operador);
    printf("Ingrese el segundo número: ");
    scanf("%d", &op.num2);

    switch (operador) {
        case '+': op.op = SUMA; break;
        case '-': op.op = RESTA; break;
        case 'x': op.op = MULTIPLICA; break;
        case '/': op.op = DIVIDE; break;
        case '%': op.op = MODULO; break;	
        case '^': op.op = POTENCIA; break;
        
        default:
            fprintf(stderr, "Operador no válido\n");
            return;
    }

    resultado = calculo_1(&op, clnt);

    if (resultado == NULL) {
        clnt_perror(clnt, "Error en la operación");
        return;
    }
    printf("Resultado: %d\n", *resultado);
}

void ejecutar_suma_vectores(CLIENT *clnt) {
    struct mi_vector v1, v2, *resultado;
    struct vectores v;  // Estructura para pasar los dos vectores juntos
    
    printf("Ingrese la cantidad de elementos del vector: ");
    scanf("%d", &v1.longitud);
    v2.longitud = v1.longitud;
    
    printf("Ingrese los elementos del primer vector: ");
    for (int i = 0; i < v1.longitud; i++) {
        scanf("%d", &v1.elementos[i]);
    }
    
    printf("Ingrese los elementos del segundo vector: ");
    for (int i = 0; i < v2.longitud; i++) {
        scanf("%d", &v2.elementos[i]);
    }

    // Asignamos los vectores a la estructura 'vectores' para pasarlos
    v.v1 = v1;
    v.v2 = v2;

    resultado = suma_vectores_1(&v, clnt);

    if (resultado == NULL) {
        clnt_perror(clnt, "Error en la suma de vectores");
        return;
    }
    
    printf("Resultado de la suma de vectores: ");
    for (int i = 0; i < resultado->longitud; i++) {
        printf("%d ", resultado->elementos[i]);
    }
    printf("\n");
}

int main(int argc, char *argv[]) {
    CLIENT *clnt;
    char *servidor;
    int opcion;

    if (argc != 2) {
        printf("Uso: %s <servidor>\n", argv[0]);
        exit(1);
    }
    
    servidor = argv[1];
    clnt = clnt_create(servidor, CALC_PROG, CALC_VER, "tcp");
    
    if (clnt == NULL) {
        clnt_pcreateerror(servidor);
        exit(1);
    }
    
    printf("Seleccione el tipo de operación:\n");
    printf("1. Operación básica (+, -, x, /, %, ^)\n");
    printf("2. Suma de vectores\n");
    printf("Opción: ");
    scanf("%d", &opcion);
    
    switch (opcion) {
        case 1:
            ejecutar_operacion_basica(clnt);
            break;
        case 2:
            ejecutar_suma_vectores(clnt);
            break;
        default:
            printf("Opción no válida\n");
    }
    
    clnt_destroy(clnt);
    return 0;
}
