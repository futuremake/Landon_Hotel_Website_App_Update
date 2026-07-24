# D387 - Hotel Website Upgrade Project Log

By Ernest Niiquaye

Started on August 5th, 2025, Tuesday.

## Pre-project notes - August 5th, 2025 at 8:00pm:
1. The project was started by cloning from the WGU GitLab
   Environment unto the engineer's computer. It seems that
   It seems that the "H2Bootstrap.java", "RoomEntityToReservableRoomResponseConverter.java", and the
   "app.component.html" files must be updated to complete task B1, and online research would be necessary
   to do so.
2. Adding a welcome message on top of the "Article" section of "app.component.html" seems to have no
   effect on the webpage. Perhaps it could be put in another place?
3. Putting the welcome message "<h2>Welcome, Traveler, to a hotel fit for a King! (or Queen.)</h2>" in 
   three different places does seemingly nothing to the main page. Why? Perhaps looking at the video:
   "D387 Displaying Messages on the Front End_Updated (panopto.com)" on the Announcements in the
   D387 Course page would help. 
4. August 6th, 2025: The Project was opened in "Intellij Idea Ultimate Edition" instead of
   "Intellij Idea Community Edition" due to a lack of TypeScript support in the community edition.
5. All three methods of making a welcome message on the website from the video:
   "D387 Displaying Messages on the Front End_Updated (panopto.com)" were tried, but none of the
   messages were seen. Perhaps there is a problem with the POM.XML like the "Course Announcements"
   said? Or the code needs to be checked? Or, the instructor himself needs to be consulted.
6. It seems that when "localhost:8080" is typed on the Chrome browser now, the "LandonHotelApp" comes 
   on, whether the actual app is running or not. Why?
7. The projects were opened on "Intellij Idea Community Edition", before they were opened on the 
   "Ultimate Edition". Could that have anything to do with this malfunction?
8. The back-end functionality for booking a room doesn't work unless the app works. Perhaps the
   other tasks can be worked on for now, and "B1" can be worked on later?
9. For task B2: Changes on the front-end to make a list of room prices in "American", "Canadian",
   and "European Union" format for each available room failed. Further analysis on the "network activity"
   on the web page indicates that "http://localhost:8080" has a status code of "304 Not Modified",
   meaning that the code doesn't change much from the last time it ran. Why? 
10. Attempting to fix the problem by clearing the browsing history of Chrome from the first day the
    App was installed failed. The tip was obtained from 
    "https://www.hostinger.com/tutorials/304-status-code". another method must be tried.
11. August 7th, 2025: After consulting with the Course Instructor, It was determined that the developer still has much
    to learn before starting the project. For now, almost all changes in the code were reset.

## Commit 1 - Part B1 - Sept. 5th, 2025 at 10:10pm (The time has been changed):
1. The Resource Bundle "langBundle" package was created with "Default", "English", and "French" file versions
   for the welcome message of the website, in the "Resources" Package.
2. The "ReservationResource" class in the "rest" package, the "app.component.ts" file, and the "app.component.html"
   file were all updated to use the "langBundle" Resource Bundle.
3. An issue has come up. When the app was activated for testing, the "/error" page came up. "DEBUG" was set up in
   "application.properties" to discover why. This is the message that came up: 
      "GET "/", parameters={},
      Mapped to ResourceHttpRequestHandler [classpath [META-INF/resources/], classpath [resources/], 
      classpath [static/], classpath [public/], ServletContext [/]],
      Resource not found,
      Completed 404 NOT_FOUND,
      "ERROR" dispatch for GET "/error", parameters={}".
   Perhaps angular could also be started through the terminal through the path 
   "C:\****\****\387-advanced-java\src\main\UI>"to make the app work.
4. The solution works. First, "ng build" was used to build the website, then "ng serve" started it, running on 
   "http://localhost:4200", instead of localhost:8080. The app works, and updates to changes, but the backend code
   still has the above errors. More work needs to be done. 
5. The "ReservationResource.java", "app.component.ts", and "app.component.html" files were updated, based on the
   first method of putting messages on the front-end, demonstrated by the video: "D387 Displaying Messages 
   on the Front End_Updated", by Carolyn Sher-DeCusatis. It works to output the different messages to the console,
   but not on the webpage itself-yet.
6. Removing the " | async" part of the message calls in the webpage "app.component.html" 
   heading enabled the messages to finally display!

## Commit 2 - Part B2 - Sept 8th, 2025 at 11:00am:
1. In "app.component.html", the room prices were output on separate lines, in "American",
   "Canadian", and "European" format, as soon as booking dates were submitted. When setting
   up the back-end and the front-end, the website takes a few moments to start up. Open it
   too soon, and it won't work. The browser just shows a page that says "Your connection is 
   insecure."

## Commit 3 - Part B3 - Sept 11th, 2025 at 1:00pm:
1. In "ReservationResource.java", the method "showPresentation()" was written, which returns
   a message for a presentation happening today, along with the current date when the program
   starts, in three different time zone formats - ET, MT, and UTC. In "app.component.ts", 
   the function "getPresentationMessage()" was added to subscribe to the data in "ReservationResource.java".
   Then, code was added to the "ngOnInit()" function to receive and use the data from 
   "getPresentationMessage()". The code loads the variables "preMessage", "presMessage", 
   "nowET", "nowMT", and "nowUTC". In "app.component.html", code was written in the heading
   to show the message and the formatted times. However, there are commas in between every word
   and space. The reason why is unknown, especially when the console shows the messages and times
   without the excessive commas. More work needs to be done. Perhaps separating the data into 
   multiple functions in "ReservationResource.java" and subscriptions in "app.component.ts" would help?
2. The above solution works! The commas are gone from the messages! However, now only one message shows
   up at a time, and that message changes everytime the page is refreshed. All the messages show up on the
   webpage console, though they show up in a different order every time the page is refreshed. More work
   needs to be done.
3. After further checking, It was determined that the "subscribe()" codes in the ngOnInit() function
   were all mapped to one variable in "app.component.ts" -- "this.presMessage". The other variables were
   left empty. That was why only one message was printed for the presentation -- which was randomized 
   due to race conditions, like in threads. Once that bug was fixed, all the messages came in the heading! 
   ...At least as much as can be seen. All the data was clearly seen in the browser console though.

## Commit 4 - Part C - Sept. 25, 2025 Thursday at 11:30am:
1. Sept. 12, 2025 - In "Docker Desktop", in the "Images Tab", in the "Learning Center", in the "Containerize Your
   Application" Walkthrough, the steps were followed to create a docker container for the app.
   Four files were written in the top directory: "README.Docker.md", "Dockerfile", "compose.yaml",
   and ".dockerignore". Then, the command "docker compose up --build" was run in the terminal to
   create an instance of the container and test it. However, it seems to have a problem: it can't
   find "./mvnw" in the directory. specifically, the Error says:

      "=> ERROR [deps 5/5] RUN --mount=type=bind,source=pom.xml,target=pom.xml
         --mount=type=cache,target=/root/.m2 ./mvnw dependency:go-offline -DskipTests                          0.4s
      ------
      > [deps 5/5] RUN --mount=type=bind,source=pom.xml,target=pom.xml     
         --mount=type=cache,target=/root/.m2 ./mvnw dependency:go-offline -DskipTests:
         0.334 /bin/sh: 1: ./mvnw: not found"
   
   And this:

      "failed to solve: process "/bin/sh -c ./mvnw dependency:go-offline -DskipTests" 
      did not complete successfully: 
         exit code: 127"

   Perhaps the Dockerfile needs to be manually changed/fixed?
   
2. Sept 19th, 2025 Fri. - After trying many ways to fix the Dockerfile's problems, only to find more
   problems to solve, the decision was made to replace the "docker init" generated Dockerfile
   with a manually-created Dockerfile, based on Section 4 of the "Docker for Beginners: DevOps
   for Java & Spring Boot" Udemy online course. The custom-Dockerfile is only 3 lines of code, 
   unlike the complex code that "docker init" makes. The custom-Dockerfile uses a .jar file called 
   "D387_sample_code-0.0.2-SNAPSHOT.jar", that was created beforehand and placed in the "/target"
   directory in the main code. To run a container app from it, first open the command line and cd
   into the "d387-advanced-java" directory. Then, type in this command:

      "docker build -t <container-name>:<image-tag> ." (The space and period are intentional.)

   to create a container from the image. Then, type in:
   
      "docker run -p 8080:8080 <container-name>:<image-tag>"(If you need help remembering what 
      the container-name and image-tag are, type "docker images" first.)
   
   to run the container. Finally, go to "localhost:8080" in any browser to see the container app in action.
   Other changes in the code include changing the line-separators in the "mvnw" file from 
   CSRF(Windows) to LF (Unix and macOS), and changing the ".dockerignore" file to stop docker from
   blocking the "/target" directory in the main code from the docker image.

3. Sept. 20th, 2025, Sat. The Dockerfile has been tested by creating an image on it called:
   "d387_010450643/landon-hotel-app-update" with the tag: "dockerfile1". The image was used
   to create a running container with this command:
      "docker run -p 8080:8080 d387_010450643/landon-hotel-app-update:dockerfile1".
   Then, the container app was tested to see if it could run, and contain all the changes in the app,
   and it passed all tests. Finally! 

4. Sept. 23rd, 2025, Tues. In order to make the container work on Windows computers, 
   the "Docker Engine" app must be opened first. It can be done on the desktop or the command line.

5. After talking with the professor, it was determined that the code still needs more work.
   First, the "-jar" file was simplified with an alias in the Dockerfile. Second, The "FROM"
   clause value was replaced with "openjdk:17". Third, the name of the image will be changed
   to "d387_010450643" from now on. Fourth, the image must be run on Docker Desktop, with
   A screenshot taken to prove that it is working. (If the app malfunctions or doesn't show,
   the command line should be used to run the docker image.) Fifth, a new clause 
   "EXPOSE 8080" was added to ensure the app would always run on port 8080.
   
   However, there are still problems to be fixed. First, seconds and nanoseconds should not
   be seen on the website's header announcements. Second, The "Docker processing tree" must
   be closed on "Task Manager" first, before Docker Desktop can be opened. Third, the 
   "Canadian price" for rooms should be formatted, not hard-coded. Finally, all the 
   messages must be seen clearly on the webpage (not just on the elements tab of the 
   browser console).

6. The program was rewritten to show the header messages better on the screen through the
   following steps: First, in "ReservationResource.java", the times were reformatted to 
   show the current year, month, day, hours, minutes, and time zone in a user-friendly 
   format. Second, in app.component.html, the app header was extended from "568px" to 
   "1300px" to show all the times and messages, even when the screen was shortened when 
   the browser console is opened. Third, price of rooms in "Canadian Currency" was
   formatted to remove the hard-codded "$".

7. Sept 24th, 2025, Wednesday: there has been some trouble testing the Dockerfile,
   because it uses a new "-jar" file, created from the code changes. Every time an image is 
   created from it and run, it crashes. It says:

      "'resourceHandlerMapping' threw exception; nested exception is 
      java.lang.IllegalStateException: No ServletContext set"

   more work must be done to create a usable "-jar" file for Docker to run.

8. A new "-jar" file was made, and a docker image/container was made with it, but it only
   shows the reformatted time zones, and no other changes on the local computer. The jar
   file was programmed to be updated everytime the local app was run though. More work
   needs to be done.

9. The Professor advised 3 tips to fix the "-jar" file problem:

      "1st: Run "ng build" in the terminal.
      2nd: Generate a new "-jar" file.
      3rd: Build a new Docker image."

   in that order. When the steps were done, the app ran locally, in the "-jar" file, and 
   in Docker. Victory! Checking with the professor must be done first though, before the
   assignment is submitted. The app does not work on Docker desktop, even though it doesn't
   generate an error. It works perfectly well on Docker CLI though.
 
10. Sept. 25, 2025, Thursday: After consulting with the professor, the code was evaluated 
    to be good enough to submit. There were some concerns, including the format of the
    room price in Canadian dollars, but overall, the code works very well. Plus, the app
    was able to run on Docker Desktop, by specifying the port number (8080) 
    just before the app runs. 

    Now, for how the app would be deployed to the cloud, the "Docker Hub" platform would 
    most likely be used. GitLab and Amazon Web Services (AWS) cloud could also be considered.

## Commit 5 - Revision - Sept 30th, 2025 Tuesday at 10:00pm:
1. Sept 28th, 2025 Sunday: The project was not accepted, because of the language bundles. They displayed well on the
   app, but they were not displayed using "Multithreading". More work needs to be done to
   enable that kind of functionality on the app.

2. Sept 30th, 2025 Tuesday: After trying several methods, the decision was made to combine
   the two language bundles into one method, and include multithreading in the method, in
   "ReservationResource.java". The action was based on the "D387 Multithreading Example"
   Panopto video in the "Additional Resources" in the "D387 group" in "WGU Connect". Then, the
   "app.component.ts" file in the front-end, "UI" package was reformatted to work with
   the new module in the back-end. When the code was tested, it worked! Both of the 
   welcome messages were put on the webpage, though the French and English messages could
   switch places every time the page refreshes. However, that proves multithreading is 
   being used in the program. A ".jar" file was then made from the working code, in the
   "target" directory. Then, that ".jar" file was used to make a docker image named
   "d387_010450643", which was containerized and tested for effectiveness. It worked!
