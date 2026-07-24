package edu.wgu.d387_sample_code.rest;


import edu.wgu.d387_sample_code.convertor.*;
import edu.wgu.d387_sample_code.entity.ReservationEntity;
import edu.wgu.d387_sample_code.entity.RoomEntity;
import edu.wgu.d387_sample_code.model.request.ReservationRequest;
import edu.wgu.d387_sample_code.model.response.ReservableRoomResponse;
import edu.wgu.d387_sample_code.model.response.ReservationResponse;
//import edu.wgu.d387_sample_code.repository.PageableRoomRepository;
import edu.wgu.d387_sample_code.repository.ReservationRepository;
import edu.wgu.d387_sample_code.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.io.InputStream;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;

@RestController
@RequestMapping(ResourceConstants.ROOM_RESERVATION_V1)
@CrossOrigin
public class ReservationResource {

    @Autowired
    ApplicationContext context;

    // @Autowired
    // PageableRoomRepository pageableRoomRepository;

    @Autowired
    RoomRepository roomRepository;

    @Autowired
    ReservationRepository reservationRepository;

    @Autowired
    ConversionService conversionService;

    @Autowired
    private RoomEntityToReservableRoomResponseConverter converter;

    static ExecutorService welcomeExecutor = newFixedThreadPool(2);

//    public static String welcome1 = "testing1";
//
//    public static String welcome2 = "testing2";
//
//    Properties properties = new Properties();

    @RequestMapping(path ="", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<ReservableRoomResponse> getAvailableRooms (
            @RequestParam(value = "checkin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkin,
            @RequestParam(value = "checkout")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate checkout, Pageable pageable) {


        RoomService roomService=context.getBean(RoomServiceImpl.class);
        ReservationService reservationService=context.getBean(ReservationServiceImpl.class);
        List<RoomEntity> allRooms=roomService.findAll();
        List<ReservationEntity> allReservations=reservationService.findAll();
        for(ReservationEntity reservationEntity: allReservations){
            LocalDate rcheckin=reservationEntity.getCheckin();
            LocalDate rcheckout=reservationEntity.getCheckout();
            if(rcheckin.isBefore(checkin)&&rcheckout.isAfter(checkin))allRooms.remove(reservationEntity.getRoomEntity());
            else if(rcheckin.isAfter(checkin)&&rcheckin.isBefore(checkout)) allRooms.remove(reservationEntity.getRoomEntity());
            else if(rcheckin.isEqual(checkin)) allRooms.remove(reservationEntity.getRoomEntity());
        }
        Page<RoomEntity> page=new PageImpl<>(allRooms);
        return page.map(converter::convert);
    }

    @RequestMapping(path = "/{roomId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RoomEntity> getRoomById(
            @PathVariable
            Long roomId) {

        Optional<RoomEntity> result  = roomRepository.findById(roomId);
        RoomEntity roomEntity= null;

        if (result.isPresent()) {
            roomEntity= result.get();
        }
        else {
            // we didn't find the employee
            //throw new RuntimeException("Did not find part id - " + theId);
            return null;
        }

        return new ResponseEntity<>(roomEntity, HttpStatus.OK);
    }

    @RequestMapping(path = "", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReservationResponse> createReservation(
            @RequestBody
            ReservationRequest reservationRequest) {

        ReservationEntity reservationEntity = conversionService.convert(reservationRequest, ReservationEntity.class);
        reservationRepository.save(reservationEntity);
        ReservationService repository=context.getBean(ReservationServiceImpl.class);
        reservationEntity=repository.findLast();
        Optional<RoomEntity> result  = roomRepository.findById(reservationRequest.getRoomId());
        RoomEntity roomEntity= null;

        if (result.isPresent()) {
            roomEntity= result.get();
        }
        else {
            // we didn't find the employee
            //throw new RuntimeException("Did not find part id - " + theId);
            return null;
        }

        roomEntity.addReservationEntity(reservationEntity);
        roomRepository.save(roomEntity);
        reservationEntity.setRoomEntity(roomEntity);

        ReservationResponse reservationResponse =
                conversionService.convert(reservationEntity, ReservationResponse.class);


        return new ResponseEntity<>(reservationResponse, HttpStatus.CREATED);
        // return new ResponseEntity<>(new ReservationResponse(), HttpStatus.CREATED);
    }

    @RequestMapping(path = "", method = RequestMethod.PUT, produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReservableRoomResponse> updateReservation(
            @RequestBody
            ReservationRequest reservationRequest) {

        return new ResponseEntity<>(new ReservableRoomResponse(), HttpStatus.OK);
    }

    @RequestMapping(path = "/{reservationId}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteReservation(
            @PathVariable
            long reservationId) {

        return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
    }

//    @RequestMapping(path="/englishmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String showEnglishMessage(){
//        Locale locale = new Locale("en");
//        ResourceBundle rb = ResourceBundle.getBundle("langBundle", locale);
//        String englishMessage = rb.getString("welcomeMessage");
//        return englishMessage;
//    }
//
//    @RequestMapping(path="/frenchmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String showFrenchMessage(){
//        Locale locale = new Locale("fr");
//        ResourceBundle rb = ResourceBundle.getBundle("langBundle", locale);
//        String frenchMessage = rb.getString("welcomeMessage");
//        return frenchMessage;
//    }

    // Display Welcome Messages: Returning an object
//    @RequestMapping(path="/englishmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showEnglishMessage(){
//        Locale locale = new Locale("en");
//        ResourceBundle rb = ResourceBundle.getBundle("langBundle", locale);
//        String englishMessage = rb.getString("welcomeMessage");
//        return new String[]{englishMessage};
//    }
//
//    @RequestMapping(path="/frenchmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showFrenchMessage(){
//        Locale locale = new Locale("fr");
//        ResourceBundle rb = ResourceBundle.getBundle("langBundle", locale);
//        String frenchMessage = rb.getString("welcomeMessage");
//        return new String[]{frenchMessage};
//    }

//    // Trial 2: Display Welcome Messages: Returning an object
//    public String getMessage(Locale inLocale){
//        ResourceBundle rb = ResourceBundle.getBundle("langBundle", inLocale);
//        String newMessage = rb.getString("welcomeMessage");
//        return newMessage;
//    }
//
//    @RequestMapping(path="/englishmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showEnglishMessage(){
//        Locale locale = new Locale("en");
//        String englishMessage = getMessage(locale);
//        return new String[]{englishMessage};
//    }
//
//    @RequestMapping(path="/frenchmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showFrenchMessage(){
//        Locale locale = new Locale("fr");
//        String frenchMessage = getMessage(locale);
//        return new String[]{frenchMessage};
//    }

//    // Trial 3: Display Welcome Messages: Returning an object
//    public void getMessage(){
//        welcomeExecutor.execute(()->{
//            try {
//                InputStream stream = new ClassPathResource("langBundle_en.properties").getInputStream();
//                properties.load(stream);
//                System.out.println(properties.getProperty("welcomeMessage"));
//                welcome1 = properties.getProperty("welcomeMessage");
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });
//
//        try {
//            Thread.sleep(1000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        welcomeExecutor.execute(()->{
//            try {
//                InputStream stream = new ClassPathResource("langBundle_fr.properties").getInputStream();
//                properties.load(stream);
//                System.out.println(properties.getProperty("welcomeMessage"));
//                welcome2 = properties.getProperty("welcomeMessage");
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });
//    }
//
//    @RequestMapping(path="/englishmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showEnglishMessage(){
//        getMessage();
//        return new String[]{welcome1};
//    }
//
//    @RequestMapping(path="/frenchmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showFrenchMessage(){
//        getMessage();
//        return new String[]{welcome2};
//    }

    // Trial 4: Display Welcome Messages: Returning an object
    @RequestMapping(path="/welcomemessages", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
    public String[] showWelcomeMessages(){
        List<String> list = new ArrayList<>();
        welcomeExecutor.execute(()->{
            try {
                Properties properties = new Properties();
                InputStream stream = new ClassPathResource("langBundle_en.properties").getInputStream();
                properties.load(stream);
                System.out.println(properties.getProperty("welcomeMessage"));
                list.add(properties.getProperty("welcomeMessage"));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        welcomeExecutor.execute(()->{
            try {
                Properties properties = new Properties();
                InputStream stream = new ClassPathResource("langBundle_fr.properties").getInputStream();
                properties.load(stream);
                System.out.println(properties.getProperty("welcomeMessage"));
                list.add(properties.getProperty("welcomeMessage"));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return list.toArray(new String[list.size()]);
    }

//    // Trial 5: Display Welcome Messages: Returning an object
//    public void getMessage(){
//        welcomeExecutor.execute(()->{
//            try {
//                InputStream stream = new ClassPathResource("langBundle_en.properties").getInputStream();
//                properties.load(stream);
//                System.out.println(properties.getProperty("welcomeMessage"));
//                welcome1 = properties.getProperty("welcomeMessage");
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });
//
//        try {
//            Thread.sleep(1000);
//        } catch (InterruptedException e) {
//            e.printStackTrace();
//        }
//
//        welcomeExecutor.execute(()->{
//            try {
//                InputStream stream = new ClassPathResource("langBundle_fr.properties").getInputStream();
//                properties.load(stream);
//                System.out.println(properties.getProperty("welcomeMessage"));
//                welcome2 = properties.getProperty("welcomeMessage");
//            } catch (Exception e) {
//                e.printStackTrace();
//            }
//        });
//    }
//
//    @RequestMapping(path="/englishmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showEnglishMessage(){
//        getMessage();
//        return new String[]{welcome1};
//    }
//
//    @RequestMapping(path="/frenchmessage", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
//    public String[] showFrenchMessage(){
//        getMessage();
//        return new String[]{welcome2};
//    }

    // Display Presentation Message: Returning an object
//    @RequestMapping(path="/presentation", method=RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
//    public String[] showPresentation(){
//        Locale loc_FR_CA = new Locale("fr", "CA");
//        String presMessage = "Don't miss the demonstration of the \"HoloSim\" - The Next Generation" +
//                " of Gaming, live at the Landon Hotel Auditorium!";
//
//        LocalDateTime nowDefault = LocalDateTime.now(); // Time to convert into zones
//
//        ZonedDateTime preET = ZonedDateTime.of(nowDefault, ZoneId.of("America/New_York")); // First Time:
//        ZonedDateTime nowET = preET.plusHours(2);                                               // Eastern Time
//        String printNowET = nowET.toString();
//
//        ZonedDateTime nowMT = ZonedDateTime.of(nowDefault, ZoneId.of("America/Phoenix")); // Second Time:
//        String printNowMT = nowMT.toString();                                                   // Mountain Time
//
//        ZonedDateTime preUTC = ZonedDateTime.of(nowDefault, ZoneId.of("UTC")); // Third Time:
//        ZonedDateTime nowUTC = preUTC.plusHours(6);                                  //   UTC Time
//        String printNowUTC = nowUTC.toString();
//
//        return new String[]{presMessage, printNowET, printNowMT, printNowUTC};
//    }

    @RequestMapping(path="/presentation", method=RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public String[] showPresentation(){
        String presMessage = "Don't miss the demonstration of the \"HoloSim\" - The Next Generation" +
                " of Gaming, live at the Landon Hotel Auditorium!";
        return new String[]{presMessage};
    }

    @RequestMapping(path="/presentationTime1", method=RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public String[] showPresentationET(){
        LocalDateTime nowDefault = LocalDateTime.now(); // Time to convert into zones

        ZonedDateTime preET = ZonedDateTime.of(nowDefault, ZoneId.of("America/New_York")); // First Time:
        ZonedDateTime nowET = preET.plusHours(2);                                               // Eastern Time

        DateTimeFormatter dtfInput = DateTimeFormatter.ofPattern("yyyy-MMM-dd HH:mm z", Locale.ENGLISH);
        String printNowET = nowET.format(dtfInput).toString();

//        String printNowET = nowUTC.toString();

        return new String[]{printNowET};
    }

    @RequestMapping(path="/presentationTime2", method=RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public String[] showPresentationMT(){
        LocalDateTime nowDefault = LocalDateTime.now(); // Time to convert into zones

        ZonedDateTime nowMT = ZonedDateTime.of(nowDefault, ZoneId.of("America/Phoenix")); // Second Time:
                                                                                                // Mountain Time

        DateTimeFormatter dtfInput = DateTimeFormatter.ofPattern("yyyy-MMM-dd HH:mm z", Locale.ENGLISH);
        String printNowMT = nowMT.format(dtfInput).toString();
//        String printNowMT = nowUTC.toString();

        return new String[]{printNowMT};
    }

    @RequestMapping(path="/presentationTime3", method=RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public String[] showPresentationUTC(){
        LocalDateTime nowDefault = LocalDateTime.now(); // Time to convert into zones

        ZonedDateTime preUTC = ZonedDateTime.of(nowDefault, ZoneId.of("UTC")); // Third Time:
        ZonedDateTime nowUTC = preUTC.plusHours(6);                                  //   UTC Time

        DateTimeFormatter dtfInput = DateTimeFormatter.ofPattern("yyyy-MMM-dd HH:mm z", Locale.ENGLISH);
        String printNowUTC = nowUTC.format(dtfInput).toString();
//        String printNowUTC = nowUTC.toString();

        return new String[]{printNowUTC};
    }

}
