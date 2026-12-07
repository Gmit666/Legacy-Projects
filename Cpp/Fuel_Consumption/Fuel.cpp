//
// Created by amitg on 21/03/2023.
//

#include "Fuel.h"

Fuel::Fuel(int day, int month, int year, float fuel, float km) {
this->day = day;
this->month = month;
this->year = year;
this->fuel = fuel;
this->km = km;
}

Fuel::Fuel() {
    int d,m,y;
    float f,k;
    cout<<"Enter fuel,km:";
    cin>>f>>k;
    cout<<"Enter date d/m/y:";
    cin>>d>>m>>y;

    this->day = d;
    this->month = m;
    this->year = y;
    this->fuel = f;
    this->km = k;
}
