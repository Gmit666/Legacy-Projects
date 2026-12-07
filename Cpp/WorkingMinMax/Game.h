//
// Created by amitg on 14/03/2023.
//

#ifndef WORKINGMINMAX_GAME_H
#define WORKINGMINMAX_GAME_H
using namespace std;
#define Size 9
#include <iostream>

class Node{
public:
    int move;
    int score;
};

class Game {
public:
Game();
~Game();
bool GameRun();
bool VsCpu();
bool Valid(int pos);
bool Win(char player);
bool Vertical(char player);
bool Horizontal(char player);
bool Diagonal(char player);
void update(int pos,char player);
void updatecpu(int pos);
void print();
int boardeval(char player);//improve
Node minimax(char player,int step);
bool Row(char player);
bool Gameover();

private:
    char *Board;
};



#endif //WORKINGMINMAX_GAME_H
