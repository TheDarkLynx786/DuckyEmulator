package duckyemulator;
import static duckyemulator.DuckyEmulator.com;
import static duckyemulator.DuckyEmulator.con;
import static duckyemulator.DuckyEmulator.defaultDelay;
import static duckyemulator.DuckyEmulator.list;
import static duckyemulator.DuckyEmulator.print;
import static duckyemulator.DuckyEmulator.robo;
import static duckyemulator.KeyBoard.keyCommand;
import static duckyemulator.KeyBoard.keyString;
import java.awt.AWTException;
import java.awt.Robot;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.io.IOException;
import static java.lang.Integer.parseInt;
import java.util.concurrent.TimeUnit;

/**
 *
 * @author STARK
 */
public class RunScript
{
   public static void runScript() throws InterruptedException, AWTException, IOException
    {

        robo = new Robot();
        con = true;  //used as a switch later in order to only allow testing and
                     //setting a default delay once
        

        //loop through all lines of ducky script
        for (int i = 0; i < list.getItemCount(); i++)
        {   
            //**********************************************
            if(con == true) //will only be tested on first loop run,
            {               //con set to false after
                //test for default delay on first line
            if (list.getItem(0).startsWith("DEFAULT_DELAY") || list.getItem(0).startsWith("DEFAULTDELAY"))
            {   
                //clean line to extract time 
                String delay = list.getItem(0);
                delay = delay.replace("DEFAULT_DELAY ", "");
                delay = delay.replace("DEFAULTDELAY ", "");
                //set default delay
                defaultDelay = parseInt(delay);
            }
              con = false;  //con is made false in order to prevent
                           //this section of code needlessy running
                           //on every loop,
            }
            
                
                System.out.println("DefDelay " + defaultDelay);
                TimeUnit.MILLISECONDS.sleep(defaultDelay);   //add a delay on every loop
                                                             //if default delay is not specified
                                                             //on line one then delay here will 
                                                             //be zero, ie no delay at all

            //***********************************************
                
            if (list.getItem(i).startsWith("REM")) //test if line is a comment, if comment do nothing
            {
                System.out.println("COMMENT FOUND");

            }else if(list.getItem(i).startsWith("ENTER")) //test for enter key, 
            {                                             //use robot class to press enter
                robo.keyPress(KeyEvent.VK_ENTER);
                robo.keyRelease(KeyEvent.VK_ENTER);   
            }
            else if (list.getItem(i).startsWith("DELAY")) //test for delay command
            {
                //clean text to get number
                com = list.getItem(i);
                com = com.replace("DELAY ", "");
                
                System.out.println("delaying for " + com + " milliseconds");
                //delay further script running for set delay time
                TimeUnit.MILLISECONDS.sleep(parseInt(com)); //parse delay to int 
                
                System.out.println("DELAY COMPLETE");

            } else if (list.getItem(i).startsWith("STRING")) //test for string to type
            {
                 //remove command STRING from line (ie cleaning)
                 print = list.getItem(i).replace("STRING ", ""); 
                 
                System.out.println(print);
                //loop through all characters in line in order 
                //to decide correct key to type
                for(int x = 0; x <= print.length() -1; x++)
                {
                    
                    //save current character to string
                    com = Character.toString(print.charAt(x));
                    keyString(com); //method to test current character and decide correct key
                                    //to press
                    Thread.sleep(15);
                }
            } else if (list.getItem(i).startsWith("GUI") || list.getItem(i).startsWith("WINDOWS")) //test for windows
            {   //clean line in order to check for second key to press in combo                    //or super key being pressed
                com = list.getItem(i).replace("WINDOWS ", "");                                     //ie key to left of alt
                com = com.replace("GUI ", "");
                com = com.toUpperCase(); //change to uppercase to prevent case sensitivity
                
                robo.keyPress(KeyEvent.VK_WINDOWS); //press and hold windows key
                keyCommand(com); //test for second key to press (will auto release)
                robo.keyRelease(KeyEvent.VK_WINDOWS); //release windows key
                
            } else if (list.getItem(i).startsWith("MENU") || list.getItem(i).startsWith("APP")) //menu test, ie similiar to right click
            {
                //use robot mouse to simulate this
                robo.mousePress(InputEvent.BUTTON3_MASK);
                robo.mouseRelease(InputEvent.BUTTON3_MASK);
                
            } else if (list.getItem(i).startsWith("SHIFT")) //test for shift command
            {
                //clean line to test for secondary key to press
                com = list.getItem(i).replace("SHIFT ", "");
                com = com.toUpperCase(); //prevent case sensitivity
                
                robo.keyPress(KeyEvent.VK_SHIFT); //hold shift
                keyCommand(com); //test and execute second key if found (releases itself)
                robo.keyRelease(KeyEvent.VK_SHIFT); //release shift
                
            } else if (list.getItem(i).startsWith("ALT") || list.getItem(i).startsWith("LALT") ) //test for alt
            {
                //clean line to find second command
                com = list.getItem(i).replace("ALT ", "");
                com = com.replace("LALT ", "");
                com = com.toUpperCase();
                
                robo.keyPress(KeyEvent.VK_ALT); //hold alt
                keyCommand(com); //find and execute second key command (releases itself)
                robo.keyRelease(KeyEvent.VK_ALT); //release alt
                
            }else if(list.getItem(i).startsWith("CONTROL") || list.getItem(i).startsWith("CTRL") || list.getItem(i).startsWith("LCTRL")) //test for control command
            {
                //clean line to find second button to press
                com = list.getItem(i).replace("CONTROL ", "");
                com = com.replace("CTRL ","");
                com = com.replace("LCTRL ","");
                com = com.toUpperCase();
                
                robo.keyPress(KeyEvent.VK_CONTROL);  //hold control
                keyCommand(com); //find and execute second button (self releases)
                robo.keyRelease(KeyEvent.VK_CONTROL); //releae control
                
            }else if(list.getItem(i).startsWith("REPEAT") )
            {
                //clean text to get number
                com = list.getItem(i);
                com = com.replace("REPEAT ", "");

                int times = parseInt(com);
                
                String last_cmd; // Last command
                try { last_cmd = list.getItem(i - 1); } // Get last command ( if there is one )
                catch(Exception e) { last_cmd = ""; } // If there is no command, safe default
                last_cmd += " ";

                System.out.println("Last Command: " + last_cmd);
                

                for (int l = 0; l < times; l++) {
                    list.add(last_cmd, i+1);
                }

                System.out.println("Command List: " + list.toString());
                         
            }
            //***********************************************************************************
            //test for a bunch of key/other commands
            else if(list.getItem(i).startsWith("DOWNARROW") || list.getItem(i).startsWith("DOWN"))
            {
                        robo.keyPress(KeyEvent.VK_DOWN);
                        robo.keyRelease(KeyEvent.VK_DOWN);
                         
            }else if(list.getItem(i).startsWith("UPARROW") || list.getItem(i).startsWith("UP"))
            {
                        robo.keyPress(KeyEvent.VK_UP);
                        robo.keyRelease(KeyEvent.VK_UP);
                         
            }else if(list.getItem(i).startsWith("LEFTARROW") || list.getItem(i).startsWith("LEFT"))
            {
                        robo.keyPress(KeyEvent.VK_LEFT);
                        robo.keyRelease(KeyEvent.VK_LEFT);
                         
            }else if(list.getItem(i).startsWith("RIGHTARROW") || list.getItem(i).startsWith("RIGHT"))
            {
                        robo.keyPress(KeyEvent.VK_RIGHT);
                        robo.keyRelease(KeyEvent.VK_RIGHT);
                         
            }else if( list.getItem(i).startsWith("ESC") )
            {
                        robo.keyPress(KeyEvent.VK_ESCAPE);
                        robo.keyRelease(KeyEvent.VK_ESCAPE);
                         
            }else if( list.getItem(i).startsWith("SPACE") )
            {
                        robo.keyPress(KeyEvent.VK_SPACE);
                        robo.keyRelease(KeyEvent.VK_SPACE);
                         
            }else if( list.getItem(i).startsWith("BACKSPACE") )
            {
                        robo.keyPress(KeyEvent.VK_BACK_SPACE);
                        robo.keyRelease(KeyEvent.VK_BACK_SPACE);
                         
            }else if( list.getItem(i).startsWith("TAB") )
            {
                        robo.keyPress(KeyEvent.VK_TAB);
                        robo.keyRelease(KeyEvent.VK_TAB);
                         
            }else if( list.getItem(i).startsWith("CAPSLOCK") )
            {
                        robo.keyPress(KeyEvent.VK_CAPS_LOCK);
                        robo.keyRelease(KeyEvent.VK_CAPS_LOCK);
                         
            }else if( list.getItem(i).startsWith("PRINTSCREEN") )
            {
                        robo.keyPress(KeyEvent.VK_PRINTSCREEN);
                        robo.keyRelease(KeyEvent.VK_PRINTSCREEN);
                         
            }else if( list.getItem(i).startsWith("SCROLLLOCK") )
            {
                        robo.keyPress(KeyEvent.VK_SCROLL_LOCK);
                        robo.keyRelease(KeyEvent.VK_SCROLL_LOCK);
                         
            }else if( list.getItem(i).startsWith("PAUSE") )
            {
                        robo.keyPress(KeyEvent.VK_PAUSE);
                        robo.keyRelease(KeyEvent.VK_PAUSE);

            }else if( list.getItem(i).startsWith("BREAK") )
            {
                        // TODO write logic for BREAK key


            }else if( list.getItem(i).startsWith("INSERT") )
            {
                        robo.keyPress(KeyEvent.VK_INSERT);
                        robo.keyRelease(KeyEvent.VK_INSERT);
            }else if( list.getItem(i).startsWith("HOME") )
            {
                        robo.keyPress(KeyEvent.VK_HOME);
                        robo.keyRelease(KeyEvent.VK_HOME);
            }else if( list.getItem(i).startsWith("PAGEUP") )
            {
                        robo.keyPress(KeyEvent.VK_PAGE_UP);
                        robo.keyRelease(KeyEvent.VK_PAGE_UP);
            }else if( list.getItem(i).startsWith("PAGEDOWN") )
            {
                        robo.keyPress(KeyEvent.VK_PAGE_DOWN);
                        robo.keyRelease(KeyEvent.VK_PAGE_DOWN);
            }else if( list.getItem(i).startsWith("DELETE") )
            {
                        robo.keyPress(KeyEvent.VK_DELETE);
                        robo.keyRelease(KeyEvent.VK_DELETE);

            }else if( list.getItem(i).startsWith("END") )
            {
                        robo.keyPress(KeyEvent.VK_END);
                        robo.keyRelease(KeyEvent.VK_END);

            }else if( list.getItem(i).startsWith("MENU") )
            {
                        robo.keyPress(KeyEvent.VK_CONTEXT_MENU);
                        robo.keyRelease(KeyEvent.VK_CONTEXT_MENU);

            }else if( list.getItem(i).startsWith("POWER") )
            {   
                // Clean text to get action
                com = list.getItem(i);
                com = com.replace("POWER ", "");
                
                // Power Commands
                switch (com) {
                    case "LOCK" -> {
                        
                        // Send computer to lock screen
                        robo.keyPress(KeyEvent.VK_WINDOWS);
                        robo.keyPress(KeyEvent.VK_L);

                        robo.keyRelease(KeyEvent.VK_L);
                        robo.keyRelease(KeyEvent.VK_WINDOWS);

                    }

                    case "SLEEP" -> {
                        
                        // Very crude code, but probably only thing that works
                        // WINDOWS ONLY
                        // If it doesn't work, try disabling hibernation or run with admin priveleges

                        Runtime.getRuntime().exec("Rundll32.exe powrprof.dll,SetSuspendState Sleep");
                        System.exit(0);

                    }

                    case "SHUTDOWN" -> {
                        
                        // Shutdown computer
                        // Only thing so far that's cross-OS
                        
                        String shutdownCmd;
                        String os = System.getProperty("os.name");

                        if ("Linux".equals(os) || "Mac OS X".equals(os)) {
                            shutdownCmd = "shutdown -h now";
                        }else if (os.contains("Windows")) {
                            shutdownCmd = "shutdown.exe -s -t 0";
                        }else {
                            throw new RuntimeException("Unsupported OS");
                        }

                        Runtime.getRuntime().exec(shutdownCmd);
                        System.exit(0);

                    }

                    case "RESTART" -> {
                        
                        // Like sleep, crude code and windows only
                        // Try disbaling hibernation or run with admin priveleges if it doesn't work

                        Runtime.getRuntime().exec("shutdown -r -t 0");
                        System.exit(0);

                    }

                    default -> {
                        System.out.println("Unrecognized POWER command");
                    }

                }
            }
            
            // Function keys
            
            else if( list.getItem(i).startsWith("F1") )
            {
                        robo.keyPress(KeyEvent.VK_F1);
                        robo.keyRelease(KeyEvent.VK_F1);

            }else if( list.getItem(i).startsWith("F2") )
            {
                        robo.keyPress(KeyEvent.VK_F2);
                        robo.keyRelease(KeyEvent.VK_F2);

            }else if( list.getItem(i).startsWith("F3") )
            {
                        robo.keyPress(KeyEvent.VK_F3);
                        robo.keyRelease(KeyEvent.VK_F3);

            }else if( list.getItem(i).startsWith("F4") )
            {
                        robo.keyPress(KeyEvent.VK_F4);
                        robo.keyRelease(KeyEvent.VK_F4);

            }else if( list.getItem(i).startsWith("F5") )
            {
                        robo.keyPress(KeyEvent.VK_F5);
                        robo.keyRelease(KeyEvent.VK_F5);

            }else if( list.getItem(i).startsWith("F6") )
            {
                        robo.keyPress(KeyEvent.VK_F6);
                        robo.keyRelease(KeyEvent.VK_F6);

            }else if( list.getItem(i).startsWith("F7") )
            {
                        robo.keyPress(KeyEvent.VK_F7);
                        robo.keyRelease(KeyEvent.VK_F7);

            }else if( list.getItem(i).startsWith("F8") )
            {
                        robo.keyPress(KeyEvent.VK_F8);
                        robo.keyRelease(KeyEvent.VK_F8);

            }else if( list.getItem(i).startsWith("F9") )
            {
                        robo.keyPress(KeyEvent.VK_F9);
                        robo.keyRelease(KeyEvent.VK_F9);

            }else if( list.getItem(i).startsWith("F10") )
            {
                        robo.keyPress(KeyEvent.VK_F10);
                        robo.keyRelease(KeyEvent.VK_F10);

            }else if( list.getItem(i).startsWith("F11") )
            {
                        robo.keyPress(KeyEvent.VK_F11);
                        robo.keyRelease(KeyEvent.VK_F11);

            }else if( list.getItem(i).startsWith("F12") )
            {
                        robo.keyPress(KeyEvent.VK_F12);
                        robo.keyRelease(KeyEvent.VK_F12);
            }

            // Media Keys

            else if ( list.getItem(i).startsWith("MK_VOLUP") )
            {
                
                // TODO write logic for all volume related keys

            }else if ( list.getItem(i).startsWith("MK_VOLDOWN") )
            {
            
            }else if ( list.getItem(i).startsWith("MK_MUTE") )
            {
                
            }else if ( list.getItem(i).startsWith("MK_PP") )
            {
                
            }else if ( list.getItem(i).startsWith("MK_NEXT") )
            {
                
            }else if ( list.getItem(i).startsWith("MK_PREV") )
            {
                
            }else if ( list.getItem(i).startsWith("MK_STOP") )
            {
                
            }

            // Numpad Keys

            else if ( list.getItem(i).startsWith("NUMLOCK") ) {

                        robo.keyPress(KeyEvent.VK_NUM_LOCK);
                        robo.keyRelease(KeyEvent.VK_NUM_LOCK);

            }else if ( list.getItem(i).startsWith("KP_SLASH") ) {

                        robo.keyPress(KeyEvent.VK_SLASH);
                        robo.keyRelease(KeyEvent.VK_SLASH);
                        
            }else if ( list.getItem(i).startsWith("KP_ASTERISK") ) {

                        robo.keyPress(KeyEvent.VK_ASTERISK);
                        robo.keyRelease(KeyEvent.VK_ASTERISK);
                        
            }else if ( list.getItem(i).startsWith("KP_MINUS") ) {

                        robo.keyPress(KeyEvent.VK_MINUS);
                        robo.keyRelease(KeyEvent.VK_MINUS);
                        
            }else if ( list.getItem(i).startsWith("KP_PLUS") ) {

                        robo.keyPress(KeyEvent.VK_PLUS);
                        robo.keyRelease(KeyEvent.VK_PLUS);
                        
            }else if ( list.getItem(i).startsWith("KP_ENTER") ) {

                        robo.keyPress(KeyEvent.VK_ENTER);
                        robo.keyRelease(KeyEvent.VK_ENTER);
                        
            }else if ( list.getItem(i).startsWith("KP_0") ) {

                        robo.keyPress(KeyEvent.VK_0);
                        robo.keyRelease(KeyEvent.VK_0);
                        
            }


            
            //*************************************************************************************
           
            //note code for extended commands is still needed

        }
        //********************************************
        System.out.println("Running Script Complete.............");
        //********************************************
    } 
}
