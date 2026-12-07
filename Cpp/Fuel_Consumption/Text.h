//
// Created by amitg on 21/03/2023.
//

#ifndef FUEL_CONSUMPTION_TEXT_H
#define FUEL_CONSUMPTION_TEXT_H
#include <iostream>
#include <fstream>
#include "Fuel.h"
using namespace std;

class Text {
public:
    Text();
    bool Exist(char *str);
    void PrintNew(Fuel f,char *str);
    void CalcTotal(Fuel **arr,int size,float *totalf,float*totalk);
    bool PrintTotal(Fuel **arr,int size,char *str);
    int Lines(char *str);
    bool Update(Fuel f,Fuel **arr,int size);
    void Total(Fuel **arr,int size);
    Fuel ** TexttoArr();

};


#endif //FUEL_CONSUMPTION_TEXT_H
