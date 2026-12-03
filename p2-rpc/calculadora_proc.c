#include <stdio.h>
#include "calculadora.h"

int *calculo_1_svc(operacion *operador, struct svc_req *req) {
    static int resultado;

    switch(operador->op){
        case SUMA:
            resultado = operador->num1 + operador->num2;
            break;

        case RESTA:
            resultado = operador->num1 - operador->num2;
            break;

        case MULTIPLICA:
            resultado = operador->num1 * operador->num2;
            break;

        case DIVIDE:
            if(operador->num2 == 0){
                resultado = 0;
            }
            else{
                resultado = operador->num1 / operador->num2;
            }
            break;
        
        case MODULO:
            resultado = operador->num1 % operador->num2;
            break;
        
        case POTENCIA:
            resultado = 1;
            for(int i = 0; i < operador->num2; i++){
                resultado *= operador->num1;
            }
            break;

        default:
            printf("Operador no válido, disponibles: '+','-','x','/','%', '^'\n");
            resultado = 0;

    }
    return &resultado;
}

mi_vector *suma_vectores_1_svc(struct vectores *vectores, struct svc_req *req) {
    static mi_vector resultado;
    resultado.longitud = vectores->v1.longitud;

    for (int i = 0; i < vectores->v1.longitud; i++) {
        resultado.elementos[i] = vectores->v1.elementos[i] + vectores->v2.elementos[i];
    }
    
    return &resultado;
}
