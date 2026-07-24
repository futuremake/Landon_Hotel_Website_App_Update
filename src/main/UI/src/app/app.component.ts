import { Component, OnInit } from '@angular/core';
import {FormControl, FormGroup} from '@angular/forms';
import {HttpClient, HttpResponse,HttpHeaders} from "@angular/common/http";
import { Observable } from 'rxjs';
import {map} from "rxjs/operators";





@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent implements OnInit{

  constructor(private httpClient:HttpClient){}

  private baseURL:string='http://localhost:8080';

  private getUrl:string = this.baseURL + '/room/reservation/v1/';
  private postUrl:string = this.baseURL + '/room/reservation/v1';
  public submitted!:boolean;
  roomsearch! : FormGroup;
  rooms! : Room[];
  request!:ReserveRoomRequest;
  currentCheckInVal!:string;
  currentCheckOutVal!:string;
  enMessage!:Observable<string>;
  frMessage!:Observable<string>;
  // preMessage!:Observable<string>;
  presMessage!:Observable<string>;
  nowET!:Observable<string>;
  nowMT!:Observable<string>;
  nowUTC!:Observable<string>;

  ngOnInit(){

    // this.enMessage = this.httpClient.get(this.baseURL + 'api/englishmessage/', {responseType: 'text'});
    // this.frMessage = this.httpClient.get(this.baseURL + 'api/frenchmessage/', {responseType: 'text'});

    this.getMessages().subscribe(
      welMessage =>{
        console.log(Object.values(welMessage));
        // this.enMessage=<any>Object.values(enMessage);
        this.enMessage=<any>welMessage[0];
        this.frMessage=<any>welMessage[1];
      }
    );

    // this.getFrenchMessage().subscribe(
    //   frMessage =>{
    //     console.log(Object.values(frMessage));
    //     this.frMessage=<any>Object.values(frMessage);
    //   }
    // );

    this.getPresentationMessage().subscribe(
      presMessage =>{
        console.log(Object.values(presMessage));
        this.presMessage=<any>Object.values(presMessage);
      }
    );

    this.getTime1Message().subscribe(
      nowET =>{
        console.log(Object.values(nowET));
        this.nowET=<any>Object.values(nowET);
      }
    );

    this.getTime2Message().subscribe(
      nowMT =>{
        console.log(Object.values(nowMT));
        this.nowMT=<any>Object.values(nowMT);
      }
    );

    this.getTime3Message().subscribe(
      nowUTC =>{
        console.log(Object.values(nowUTC));
        this.nowUTC=<any>Object.values(nowUTC);
      }
    );

    this.roomsearch= new FormGroup({
      checkin: new FormControl(' '),
      checkout: new FormControl(' ')
    });

    //     this.rooms=ROOMS;


    const roomsearchValueChanges$ = this.roomsearch.valueChanges;

    // subscribe to the stream
    roomsearchValueChanges$.subscribe(x => {
      this.currentCheckInVal = x.checkin;
      this.currentCheckOutVal = x.checkout;
    });
  }

  onSubmit({value,valid}:{value:Roomsearch,valid:boolean}){
    this.getAll().subscribe(

      rooms => {console.log(Object.values(rooms)[0]);this.rooms=<Room[]>Object.values(rooms)[0]; }


    );
  }
  reserveRoom(value:string){
    this.request = new ReserveRoomRequest(value, this.currentCheckInVal, this.currentCheckOutVal);

    this.createReservation(this.request);
  }
  createReservation(body:ReserveRoomRequest) {
    let bodyString = JSON.stringify(body); // Stringify payload
    let headers = new Headers({'Content-Type': 'application/json'}); // ... Set content type to JSON
    // let options = new RequestOptions({headers: headers}); // Create a request option

    const options = {
      headers: new HttpHeaders().append('key', 'value'),

    }

    this.httpClient.post(this.postUrl, body, options)
      .subscribe(res => console.log(res));
  }

  /*mapRoom(response:HttpResponse<any>): Room[]{
    return response.body;
  }*/

  getAll(): Observable<any> {


    return this.httpClient.get(this.baseURL + '/room/reservation/v1?checkin='+ this.currentCheckInVal + '&checkout='+this.currentCheckOutVal, {responseType: 'json'});
  }

  getMessages(): Observable<any> {
    return this.httpClient.get(this.baseURL + '/room/reservation/v1/welcomemessages', {responseType: 'json'});
  }

  // getFrenchMessage(): Observable<any> {
  //   return this.httpClient.get(this.baseURL + '/room/reservation/v1/frenchmessage', {responseType: 'json'});
  // }

  getPresentationMessage(): Observable<any> {
    return this.httpClient.get(this.baseURL + '/room/reservation/v1/presentation', {responseType: 'json'});
  }

  getTime1Message(): Observable<any> {
    return this.httpClient.get(this.baseURL + '/room/reservation/v1/presentationTime1', {responseType: 'json'});
  }

  getTime2Message(): Observable<any> {
    return this.httpClient.get(this.baseURL + '/room/reservation/v1/presentationTime2', {responseType: 'json'});
  }

  getTime3Message(): Observable<any> {
    return this.httpClient.get(this.baseURL + '/room/reservation/v1/presentationTime3', {responseType: 'json'});
  }

}



export interface Roomsearch{
  checkin:string;
  checkout:string;
}




export interface Room{
  id:string;
  roomNumber:string;
  price:string;
  links:string;

}
export class ReserveRoomRequest {
  roomId:string;
  checkin:string;
  checkout:string;

  constructor(roomId:string,
              checkin:string,
              checkout:string) {

    this.roomId = roomId;
    this.checkin = checkin;
    this.checkout = checkout;
  }
}

/*
var ROOMS: Room[]=[
  {
  "id": "13932123",
  "roomNumber" : "409",
  "price" :"20",
  "links" : ""
},
{
  "id": "139324444",
  "roomNumber" : "509",
  "price" :"30",
  "links" : ""
},
{
  "id": "139324888",
  "roomNumber" : "609",
  "price" :"40",
  "links" : ""
}
] */

