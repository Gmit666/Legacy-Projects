//
// Created by amitg on 18/01/2023.
//

#ifndef LINKEDLIST_LINKEDLIST_H
#define LINKEDLIST_LINKEDLIST_H
#include <iostream>
using namespace std;

class Node{
public:
    Node();
    Node(int key);
private:
    int key;
    Node *Next;
};

class LinkedList {
public:
    friend class Node;
    LinkedList();
    LinkedList(int key);

private:
    Node *Root;
};


#endif //LINKEDLIST_LINKEDLIST_H
