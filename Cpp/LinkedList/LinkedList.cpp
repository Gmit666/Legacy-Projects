//
// Created by amitg on 18/01/2023.
//

#include "LinkedList.h"

Node::Node() {
    key = 'E';
    while(key == 'E')
    {
        cout<<"Enter key value: ";
        cin>>key;
    }
    Next = NULL;
}

Node::Node(int key) {
    this->key = key;
    Next = NULL;
}

LinkedList::LinkedList() {

}