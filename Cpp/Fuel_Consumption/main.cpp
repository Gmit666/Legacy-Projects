#include <iostream>
#include "Text.h"
#include "Fuel.h"
using namespace std;
void menu();
void Free(Fuel **arr,int size);
void printarr(Fuel **arr,int size);

int main() {
    int choice = 0;
    Text t;
    Fuel **arr = t.TexttoArr();
    int size = t.Lines("Fuel.txt") - 1;

    while(choice != 3)
    {
        menu();
        cin>>choice;
        switch(choice)
        {
            case 1:
            {
                Fuel f;
                t.Update(f,arr,size);
                Free(arr,size);
                arr = t.TexttoArr();
                size+=1;
                break;
            }
            case 2:
            {
                t.Total(arr,size);
                break;
            }
            case 3:
            {
                cout<<"Bye bye."<<endl;
                break;
            }
            default:
            {
                cout<<"Exit using default option"<<endl;
                break;
            }
        }
    }

    Free(arr,size);
    return 0;
}

void menu()
{
    cout<<"1.Update file"<<endl;
    cout<<"2.Print total"<<endl;
    cout<<"3.Quit"<<endl;
}

void Free(Fuel **arr,int size)
{
    int i;
    for(i=0;i<size;i++)
    {
        delete arr[i];
    }
    delete arr;
}

void printarr(Fuel **arr,int size)
{
    int i = 0;
    for(i=0;i<size;i++)
    {
        cout <<arr[i]->Getday()<<" "<<arr[i]->GetMonth()<<" "<<arr[i]->GetYear()<<" ";
        cout<< arr[i]->GetFuel()<<" "<<arr[i]->GetKm()<<endl;
    }
}