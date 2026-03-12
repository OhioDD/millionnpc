TESTING YOUR PLUGIN ON PAPER 1.21.8
====================================

Setup Complete! Here's what I did:
- Downloaded Paper 1.21.8 (build 60)
- Created plugins folder
- Copied your MillionNPC plugin

NEXT STEPS:

1. First Run (Accept EULA):
   - Double-click start.bat
   - Server will generate files and stop
   - Open eula.txt
   - Change "eula=false" to "eula=true"
   - Save and close

2. Start Server:
   - Double-click start.bat again
   - Wait for "Done!" message
   - Server is ready!

3. Connect & Test:
   - Open Minecraft 1.21.8
   - Multiplayer > Add Server
   - Server Address: localhost
   - Join and test your NPC commands!

4. Test Commands:
   /npc create test TestNPC
   /npc list
   /npc edit test <property> <value>
   
5. Check Logs:
   - Look in logs/latest.log for any errors
   - Plugin should load successfully

REBUILDING PLUGIN:
After making code changes, run from main project folder:
   gradlew.bat jar
   copy build\libs\*.jar test-server\plugins\
   
Then restart the server to test changes.
