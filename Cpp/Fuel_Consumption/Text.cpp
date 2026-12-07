//
// Created by amitg on 21/03/2023.
//

#include "Text.h"

Text::Text() {
    fstream x;
    char str[] = {"Fuel.txt"};
    if(!Exist(str))
    {
        x.open(str,ios::out);
        if(x.is_open())
        {
            x.close();
        }
    }
}

bool Text::Exist(char *str) {
    fstream x;
    x.open(str,ios::in);
    if(x.is_open())
    {
        x.close();
        return true;
    }
    return false;
}

void Text::PrintNew(Fuel f,char *str) {
    fstream f1;
    f1.open(str,ios::app);
    if(f1.is_open())
    {
        f1<<f.Getday()<<"/"<<f.GetMonth()<<"/"<<f.GetYear()<<" ";
        f1<<f.GetFuel()<<"L "<<f.GetKm()<<"Km"<<endl;
        f1.close();
    }

}

void Text::CalcTotal(Fuel **arr,int size,float *totalf,float*totalk) {
    int i;
    float ftot = 0,ktot = 0;
    for(i=0;i<size;i++)
    {
        ftot+= arr[i]->GetFuel();
        ktot+= arr[i]->GetKm();
    }
    *totalf = ftot;
    *totalk = ktot;
}

bool Text::PrintTotal(Fuel **arr,int size,char *str) {
    float totalf = 0,totalk = 0,*f = &totalf,*k = &totalk;
    CalcTotal(arr,size,f,k);
    fstream file;
    file.open(str,ios::app);
    if(file.is_open())
    {
        file<<"Total - Fuel: "<<totalf<<" - Km: "<<totalk<<endl;
        file.close();
        return true;
    }
    return false;
}

int Text::Lines(char *str) {
    fstream f;
    int score = 0;
    f.open(str,ios::in);
    string line;
    if(f.is_open())
    {
        while(getline(f,line))
        {
            score++;
        }
        f.close();
    }
    return score;
}

bool Text::Update(Fuel f,Fuel **arr,int size) {
    char str1[] = {"Fuel.txt"};
    int i;
    fstream file;
    file.open(str1,ios::out);
    if(file.is_open())
    {
        for(i=0;i<size;i++)
        {
            PrintNew(arr[i][0],str1);
        }
    }
    PrintNew(f,str1);
    PrintTotal(arr,size,str1);
    file.close();
    return true;
}

void Text::Total(Fuel **arr,int size) {
    float totalf = 0,totalk = 0,*f = &totalf,*k = &totalk;
    CalcTotal(arr,size,f,k);
    cout<<"Fuel: "<<totalf<<"Km: "<<totalk<<endl;
}

Fuel **Text::TexttoArr() {
    char str[] = {"Fuel.txt"};
    int size = Lines(str) - 1,i = 0,d,m,y;
    float f,k;
    char c;
    if(size < 0 )
    {
        size = 0;
    }
    if(size == 0)
    {
        return NULL;
    }
    Fuel **arr = new Fuel*[size];
    fstream file;
    file.open(str,ios::in);
    if(file.is_open())
    {
        for(i=0;i<size;i++)
        {
            file>>d>>c>>m>>c>>y;
            file>>f>>c>>k>>c>>c;
            arr[i] = new Fuel(d,m,y,f,k);
        }
        file.close();
    }
    return arr;
}


