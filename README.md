Steps to startup application locally for Verification

1. Have Java 17 installed in your local machine. Open a prompt and type "java -version" to check your installed Java version
2. Have Git installed in your local machine. Open a prompt and type "git --version" to check your Git version
3. Pull the project from Git repo to your local folder
4. Open the local project root folder and open a prompt/shell/command line
5. On Windows, run "mvnw.cmd spring-boot:run to download maven if maven is absent, then compile and run the application.
   On Linux, run ./mvnw spring-boot:run to download maven if maven is absent, then compile and run the application.
6. Open a browser and visit url "localhost:8080/main.html" and you are ready to try out the application
   

Some important points about the application

1. This application uses H2 database with file persistence for local startup for verification. 
The H2 storage file "swe_data.mv.db"and "swe_data.trace.db" are located at the project root folder.

2. Spring Batch is used to load, process, and import predefined user data from "default_users.xlxs" and "default_users.csv" located at project resources folder
when the project starts up. Complete full user list can be found in "all_default_users.txt" at project root folder to retrieve the usernames and plain text passwords.

3. Users are categorized into registered users and guests. Registered users are from predefined user data. Guests are created when invitation extended to them.

4. Registered user can login with username and password. Invited guest can only login with session invitation login

5. A registered user can create a new session. Only session owner can invite other registered users and guests to the session.
Invited registered users can see the session in the session list and perform subsequent actions (submit restaurant & pick restaurant).
Session owner, however, needs to copy the guest invitation link and send it to guest via SMS/Email/Whatsapp/Wechat/Line/Telegram.

6. Invited guests required to open a browser and visit the invitation link, then they will get auto-login and submit a restaurant.

7. Login session (for registered users and guests) is valid for 10 minutes. Session invitation link is valid for 10 days. 
Registered users need to login with username and password again.
Guests need to revisit the invitation link (while link is still valid) to get auto-login again

8. The invitee who submits the first restaurant submission gets to pick a random session.

9. When a restaurant has been picked, no new submission will be accepted.

10. Api documentation can be found at "http://localhost:8080/v3/api-docs", and Swagger UI at "http://localhost:8080/swagger-ui/index.htm" after the project starts up.


