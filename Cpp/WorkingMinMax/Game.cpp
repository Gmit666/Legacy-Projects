//
// Created by amitg on 14/03/2023.
//

#include "Game.h"

Game::Game() {
    int i;
    Board = new char[Size];
    for(i=0;i<Size;i++)
    {
        Board[i] = '-';
    }

}

void Game::print() {
    int i,c = 0;
    for(i=0;i<Size;i++)
    {
        if(c == 3)
        {
            cout<<endl;
            c=0;
        }
        cout<<Board[i];
        if(c != 2)
        {
            cout<<" ";
        }
        c++;
    }
    cout<<endl;
}

Game::~Game() {
    delete this->Board;
}

bool Game::Valid(int pos) {
    if(pos < 0 || pos > Size-1)
    {
        return false;
    }
    if(Board[pos] != '-')
    {
        return false;
    }
    return true;
}

void Game::update(int pos, char player) {
    while(!Valid(pos))
    {
        cout<<"Not valid re-enter"<<endl;
        cin>>pos;
    }
    Board[pos] = player;
}

bool Game::Win(char player) {
    if(Horizontal(player)|| Vertical(player)|| Diagonal(player))
    {
        return true;
    }
    return false;
}

bool Game::Vertical(char player) {
    if(Board[0] == player && Board[3] == player && Board[6] == player)
    {
        return true;
    }
    if(Board[1] == player && Board[4] == player && Board[7] == player)
    {
        return true;
    }
    if(Board[2] == player && Board[5] == player && Board[8] == player)
    {
        return true;
    }
    return false;
}

bool Game::Horizontal(char player) {
    if(Board[0] == player && Board[1] == player && Board[2] == player)
    {
        return true;
    }
    if(Board[3] == player && Board[4] == player && Board[5] == player)
    {
        return true;
    }
    if(Board[6] == player && Board[7] == player && Board[8] == player)
    {
        return true;
    }
    return false;
}

bool Game::Diagonal(char player) {
    if(Board[0] == player && Board[4] == player && Board[8] == player)
    {
        return true;
    }
    if(Board[2] == player && Board[4] == player && Board[6] == player)
    {
        return true;
    }
    return false;
}

bool Game::GameRun() {
    int count = 0,PosX,PosY;
    print();
    while(count != Size*2)
    {
        cout<<"Enter X:";
        cin>>PosX;
        update(PosX,'X');
        if(Win('X'))
        {
            print();
            cout<<"X Win"<<endl;
            break;
        }
        print();
        cout<<"Enter Y:";
        cin>>PosY;
        update(PosY,'O');
        if(Win('O'))
        {
            print();
            cout<<"O Win"<<endl;
            break;
        }
        print();
        count++;
    }

    return true;
}

bool Game::VsCpu() {
    int count = 0,PosX,PosY,step = 3;
    Node move;
    print();
    while(count != Size*2)
    {
        cout<<"Enter X:";
        cin>>PosX;
        update(PosX,'X');
        if(Win('X'))
        {
            print();
            cout<<"X Win"<<endl;
            return true;
        }

        print();
        if(Gameover())
        {
            break;
        }
        cout<<"Enter Y:";
        move = minimax('O',step);
        PosY = move.move;
        cout<<PosY<<endl;
        updatecpu(PosY);
        if(Win('O'))
        {
            print();
            cout<<"O Win"<<endl;
            return  true;
        }

        print();
        if(Gameover())
        {
            break;
        }
        count++;
    }
    cout<<"Draw"<<endl;
    return true;
}

int Game::boardeval(char player) {
    int score = 0;
    if(Win(player))
    {
        score+=2;
    }
    if(Row(player))
    {
        score+=2;
    }
    if(Gameover())
    {
        score++;
    }
    if(player == 'X')
    {
       score*=-1;
    }

    return score;
}

Node Game::minimax(char player, int step) {
    int i,max,min,maxmove,minmove;
    char nextplayer;
    if(Board[4] == '-')
    {
        Node move;
        move.move = 4;
        return move;
    }
    if(step == 0||Gameover())
    {
        Node move;
        move.score = boardeval(player);
        return move;
    }
    step--;
    if(player == 'O')
    {
        nextplayer = 'X';
    }
    else
    {
        nextplayer = 'O';
    }
    max = -1000;
    min = 1000;
    for(i=0;i<Size;i++)
    {
        if(!Valid(i))
        {
            continue;
        }
        Board[i] = player;
        Node move = minimax(nextplayer,step);
        if(move.score > max)
        {
            max = move.score;
            maxmove = i;
        }
        if(move.score < min)
        {
            min = move.score;
            minmove = i;
        }
        Board[i] = '-';
    }
    if(player == 'O')
    {
        Node move;
        move.score = max;
        move.move = maxmove;
        return move;
    }
    else
    {
        Node move;
        move.score = min;
        move.move = minmove;
        return move;
    }
}

void Game::updatecpu(int pos) {
    Board[pos] = 'O';
}

bool Game::Gameover() {
    int i;
    for(i=0;i<Size;i++)
    {
        if(Board[i] == '-')
        {
            return false;
        }
    }
    return true;
}

bool Game::Row(char player) {
    int i;
    for(i=0;i<3;i++)
    {
        if(Board[0 + i*3] == player && Board[1 + i*3] == player || Board[1 + i*3] == player && Board[2 + i*3] == player )
        {
            return true;
        }
        if(Board[0 + i] == player && Board[3 + i] == player || Board[3 + i] == player && Board[6 + i] == player )
        {
            return true;
        }
    }
    if(Board[0] == player && Board[4] == player)
    {
        return true;
    }
    if(Board[4] == player && Board[8] == player)
    {
        return true;
    }
    if(Board[2] == player && Board[4] == player)
    {
        return true;
    }
    if(Board[4] == player && Board[6] == player)
    {
        return true;
    }
    return false;
}


