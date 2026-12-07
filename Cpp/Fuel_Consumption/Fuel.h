//
// Created by amitg on 21/03/2023.
//

#ifndef FUEL_CONSUMPTION_FUEL_H
#define FUEL_CONSUMPTION_FUEL_H
#include <iostream>
using namespace std;


class Fuel {
public:
    Fuel();
    Fuel(int day,int month,int year,float fuel,float km);
    int Getday(){return day;};
    int GetMonth(){return month;};
    int GetYear(){return year;};
    float GetFuel(){return fuel;};
    float GetKm(){return km;};

private:
    int day,month,year;
    float fuel;
    float km;
};


#endif //FUEL_CONSUMPTION_FUEL_H
