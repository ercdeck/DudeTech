package com.crafthydro.dudetech;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.eclipse.paho.client.mqttv3.MqttMessage;

import java.nio.charset.StandardCharsets;
import java.sql.Time;
import java.util.LinkedList;

public class RoomSettingsFragment extends Fragment{

    private String TITLE;
    private String TOPIC;
    private View view;
    private float dayTemp;
    private float dayRH;
    private float nightTemp;
    private float nightRH;
    private String lightsoffTime;
    private String lightsonTime;
    private byte[] acStates;
    private byte[] dhStates;
    private boolean changeLockout = false;

    private boolean mBound = false;
    private LinkedList<MainActivity.MMessage> outboundMessageQueue;

//    public RoomSettingsFragment(String title, String topic) {
//        TITLE = title;
//        setTopic(topic);
//        acStates = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
//        dhStates = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
//
//    }

    public RoomSettingsFragment(String title, String topic, LinkedList<MainActivity.MMessage> mq) {
        TITLE = title;
        setTopic(topic);
        acStates = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
        dhStates = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
        outboundMessageQueue = mq;
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        view = inflater.inflate(R.layout.fragment_room_settings, container, false);

        EditText et = view.findViewById(R.id.dayTemp);
        et.setText(String.valueOf(dayTemp));
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    dayTemp = Float.parseFloat(charSequence.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        et = view.findViewById(R.id.nightTemp);
        et.setText(String.valueOf(nightTemp));
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    nightTemp = Float.parseFloat(charSequence.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        et = view.findViewById(R.id.dayRH);
        et.setText(String.valueOf(dayRH));
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    dayRH = Float.parseFloat(charSequence.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        et = view.findViewById(R.id.nightRH);
        et.setText(String.valueOf(nightRH));
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    nightRH = Float.parseFloat(charSequence.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        et = view.findViewById(R.id.lightsOff);
        et.setText(String.valueOf(lightsoffTime));
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    lightsoffTime = charSequence.toString();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        et = view.findViewById(R.id.lightsOn);
        et.setText(String.valueOf(lightsonTime));
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length() > 0) {
                    lightsonTime = charSequence.toString();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        Button b = (Button)view.findViewById(R.id.dh1Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.dh2Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.dh3Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.dh4Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.dh5Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.dh6Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.dh7Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.dh8Button);
        b.setOnClickListener( new DHClickListener() );
        b = (Button)view.findViewById(R.id.ac1Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.ac2Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.ac3Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.ac4Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.ac5Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.ac6Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.ac7Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.ac8Button);
        b.setOnClickListener( new ACClickListener() );
        b = (Button)view.findViewById(R.id.btnAllOff);
        b.setOnClickListener( new AllOffClickListener() );
        b = (Button)view.findViewById(R.id.btnAllAuto);
        b.setOnClickListener( new AllAutoClickListener() );
        return view;
    }

    public String getTitle() {
        return TITLE;
    }

    public void setTitle(String s) {
        TITLE = s;
    }

    public void populate(String s) {
        try {
            JsonObject jsonObj = new JsonParser().parse(s).getAsJsonObject();
            dayTemp = Float.parseFloat(jsonObj.get("default_setpoint").toString());
            dayRH = Float.parseFloat(jsonObj.get("rh_setpoint").toString());
            nightTemp = Float.parseFloat(jsonObj.get("lightsoff_setpoint").toString());
            nightRH = Float.parseFloat(jsonObj.get("lightsoff_rh").toString());
            lightsoffTime = jsonObj.get("lightsoff_time").getAsString();
            lightsonTime = jsonObj.get("lightson_time").getAsString();

            EditText et = view.findViewById(R.id.dayTemp);
            et.setText(String.valueOf(dayTemp));
            et = view.findViewById(R.id.nightTemp);
            et.setText(String.valueOf(nightTemp));
            et = view.findViewById(R.id.dayRH);
            et.setText(String.valueOf(dayRH));
            et = view.findViewById(R.id.nightRH);
            et.setText(String.valueOf(nightRH));
            et = view.findViewById(R.id.lightsOff);
            et.setText(String.valueOf(lightsoffTime));
            et = view.findViewById(R.id.lightsOn);
            et.setText(String.valueOf(lightsonTime));
        } catch (Exception e) {
            String str = e.getLocalizedMessage();
        }
    }

    public String getTopic() {
        return TOPIC;
    }

    public void setTopic(String TOPIC) {
        this.TOPIC = TOPIC;
    }

    public float getDayTemp() {

        try {
            return dayTemp;
        } catch (Exception e) {
            return 0.0F;
        }
    }

    public void setDayTemp(float f) {
        dayTemp = f;
        try {
            EditText et = view.findViewById(R.id.dayTemp);
            et.setText(String.valueOf(f));
        } catch (Exception e) {
        }
    }

    public float getDayRH() {

        try {
            return dayRH;
        } catch (Exception e) {
            return 0.0F;
        }
    }

    public void setDayRH(float f) {
        dayRH = f;
        try {
            EditText et = view.findViewById(R.id.dayRH);
            et.setText(String.valueOf(f));
        } catch (Exception e) {
        }
    }

    public float getNightTemp() {

        try {
            return nightTemp;
        } catch (Exception e) {
            return 0.0F;
        }
    }

    public void setNightTemp(float f) {
        nightTemp = f;
        try {
            EditText et = view.findViewById(R.id.nightTemp);
            et.setText(String.valueOf(f));
        } catch (Exception e) {
        }
    }

    public float getNightRH() {

        try {
            return nightRH;
        } catch (Exception e) {
            return 0.0F;
        }
    }

    public void setNightRH(float f) {
        nightRH = f;
        try {
            EditText et = view.findViewById(R.id.nightRH);
            et.setText(String.valueOf(f));
        } catch (Exception e) {
        }
    }

    public String getLightsOffTime() {

        try {
            return lightsoffTime;
        } catch (Exception e) {
            return "00:00";
        }
    }

    public void setLightsOffTime(Time t) {
        lightsoffTime = t.toString();
        try {
            EditText et = view.findViewById(R.id.lightsOff);
            et.setText(t.toString());
        } catch (Exception e) {
        }
    }

    public String getLightsOnTime() {

        try {
            return lightsonTime;
        } catch (Exception e) {
            return "00:00";
        }
    }

    public void setLightsOnTime(Time t) {
        lightsonTime = t.toString();
        try {
            EditText et = view.findViewById(R.id.lightsOn);
            et.setText(t.toString());
        } catch (Exception e) {
        }
    }

    public void publish() {
        float dayTemp = this.getDayTemp();
        float dayRH = this.getDayRH();
        float nightTemp = this.getNightTemp();
        float nightRH = this.getNightRH();
        String lightsOff = this.getLightsOffTime();
        String lightsOn = this.getLightsOnTime();
        String payload = String.format("{\n" +
                "  \"default_setpoint\": %.1f, \n" +
                "  \"rh_setpoint\": %.1f, \n" +
                "  \"lightsoff_setpoint\": %.1f, \n" +
                "  \"lightsoff_rh\": %.1f, \n" +
                "  \"lightsoff_time\": \"%s\", \n" +
                "  \"lightson_time\": \"%s\" \n}", dayTemp, dayRH, nightTemp, nightRH, lightsOff, lightsOn);

        MqttMessage msg = new MqttMessage();
        msg.setPayload(payload.getBytes(StandardCharsets.UTF_8));
        msg.setQos(1);
        msg.setRetained(true);
        outboundMessageQueue.add((new MainActivity.MMessage(this.getTopic(), msg)));
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(R.string.app_name);
        builder.setMessage("Settings submitted");
        //builder.setIcon(R.drawable.ic_launcher);
        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                dialog.dismiss();


            }
        });
        AlertDialog alert = builder.create();
        alert.show();
    }

    public void setACState(String msg)
    {
        changeLockout = true;
        JsonObject jObj = new JsonParser().parse(msg).getAsJsonObject();//.getJSONObject(msg);
        for(String key : jObj.keySet())
        {
            JsonObject acObj = jObj.get(key).getAsJsonObject();
            int idx = acObj.get("index").getAsInt();
            boolean manualMode = acObj.get("manual").getAsBoolean();
            byte mode = acObj.get("mode").getAsByte();
            acStates[idx] = (byte) ((!manualMode) ? 3+mode : mode);
        }
        try {
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {

                    switch(acStates[0])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac1Button)).setText("AC1 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac1Button)).setText("AC1 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac1Button)).setText("AC1 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac1Button));
                            b.setText("AC1 Aut" + ((acStates[0]==3) ? "O" : (acStates[0]==4) ? "L" : "H"));
                            break;
                    }
                    switch(acStates[1])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac2Button)).setText("AC2 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac2Button)).setText("AC2 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac2Button)).setText("AC2 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac2Button));
                            b.setText("AC2 Aut" + ((acStates[1]==3) ? "O" : (acStates[1]==4) ? "L" : "H"));
                            break;
                    }
                    switch(acStates[2])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac3Button)).setText("AC3 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac3Button)).setText("AC3 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac3Button)).setText("AC3 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac3Button));
                            b.setText("AC3 Aut" + ((acStates[2]==3) ? "O" : (acStates[2]==4) ? "L" : "H"));
                            break;
                    }
                    switch(acStates[3])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac4Button)).setText("AC4 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac4Button)).setText("AC4 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac4Button)).setText("AC4 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac4Button));
                            b.setText("AC4 Aut" + ((acStates[3]==3) ? "O" : (acStates[3]==4) ? "L" : "H"));
                            break;
                    }
                    switch(acStates[4])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac5Button)).setText("AC5 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac5Button)).setText("AC5 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac5Button)).setText("AC5 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac5Button));
                            b.setText("AC5 Aut" + ((acStates[4]==3) ? "O" : (acStates[4]==4) ? "L" : "H"));
                            break;
                    }
                    switch(acStates[5])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac6Button)).setText("AC6 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac6Button)).setText("AC6 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac6Button)).setText("AC6 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac6Button));
                            b.setText("AC6 Aut" + ((acStates[5]==3) ? "O" : (acStates[5]==4) ? "L" : "H"));
                            break;
                    }
                    switch(acStates[6])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac7Button)).setText("AC7 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac7Button)).setText("AC7 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac7Button)).setText("AC7 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac7Button));
                            b.setText("AC7 Aut" + ((acStates[6]==3) ? "O" : (acStates[6]==4) ? "L" : "H"));
                            break;
                    }
                    switch(acStates[7])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.ac8Button)).setText("AC8 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.ac8Button)).setText("AC8 Low");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.ac8Button)).setText("AC8 High");
                            break;
                        default:
                            Button b = ((Button)view.findViewById(R.id.ac8Button));
                            b.setText("AC8 Aut" + ((acStates[7]==3) ? "O" : (acStates[7]==4) ? "L" : "H"));
                            break;
                    }

                }
            });

        }
        catch(Exception e){
            String s = e.getLocalizedMessage();

        }
        changeLockout = false;
    }

    public void setDHState(String msg)
    {
        JsonObject jObj = new JsonParser().parse(msg).getAsJsonObject();//.getJSONObject(msg);
        for(String key : jObj.keySet())
        {
            JsonObject acObj = jObj.get(key).getAsJsonObject();
            int idx = acObj.get("index").getAsInt();
            boolean manualMode = acObj.get("manual").getAsBoolean();
            byte mode = acObj.get("mode").getAsByte();
            //dhStates[idx] = (byte) ((!manualMode) ? 0 : (mode == 0) ? 1 : (mode == 1) ? 2 : 3);
            dhStates[idx] = (byte) ((manualMode) ? mode : mode+2);
        }
        try {
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    switch(dhStates[0])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh1Button)).setText("DH1 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh1Button)).setText("DH1 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh1Button)).setText("DH1 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh1Button)).setText("DH1 AOn");
                            break;
                    }
                    switch(dhStates[1])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh2Button)).setText("DH2 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh2Button)).setText("DH2 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh2Button)).setText("DH2 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh2Button)).setText("DH2 AOn");
                            break;
                    }
                    switch(dhStates[2])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh3Button)).setText("DH3 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh3Button)).setText("DH3 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh3Button)).setText("DH3 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh3Button)).setText("DH3 AOn");
                            break;
                    }
                    switch(dhStates[3])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh4Button)).setText("DH4 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh4Button)).setText("DH4 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh4Button)).setText("DH4 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh4Button)).setText("DH4 AOn");
                            break;
                    }
                    switch(dhStates[4])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh5Button)).setText("DH5 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh5Button)).setText("DH5 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh5Button)).setText("DH5 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh5Button)).setText("DH5 AOn");
                            break;
                    }
                    switch(dhStates[5])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh6Button)).setText("DH6 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh6Button)).setText("DH6 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh6Button)).setText("DH6 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh6Button)).setText("DH6 AOn");
                            break;
                    }
                    switch(dhStates[6])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh7Button)).setText("DH7 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh7Button)).setText("DH7 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh7Button)).setText("DH7 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh7Button)).setText("DH7 AOn");
                            break;
                    }
                    switch(dhStates[7])
                    {
                        case 0:
                            ((Button)view.findViewById(R.id.dh8Button)).setText("DH8 Off");
                            break;
                        case 1:
                            ((Button)view.findViewById(R.id.dh8Button)).setText("DH8 On");
                            break;
                        case 2:
                            ((Button)view.findViewById(R.id.dh8Button)).setText("DH8 AOff");
                            break;
                        case 3:
                            ((Button)view.findViewById(R.id.dh8Button)).setText("DH8 AOn");
                            break;
                    }
                }
            });
        }
        catch(Exception e){
                String s = e.getLocalizedMessage();

            }
    }

//    @Override
//    public void onCheckedChanged(RadioGroup radioGroup, int i) {
//        if(changeLockout)return;
//        AppCompatRadioButton rb = view.findViewById(i);
//        String group = getRadioGroupText(radioGroup);
//        String selection = rb.getText().toString();
//        JsonObject jObj = new JsonObject();
//        int mode = (selection.compareTo("Off")==0) ? 0 : (selection.compareTo("Low")==0) ? 1 : 2;
//        jObj.addProperty("device_name", group);
//        jObj.addProperty("manual_mode", !(selection.compareToIgnoreCase("Auto")==0));
//        jObj.addProperty("device_mode", mode);
//        MqttMessage msg = new MqttMessage(jObj.toString().getBytes(StandardCharsets.UTF_8));
//        msg.setQos(1);
//        msg.setRetained(false);
//        try {
//            requireActivity().runOnUiThread(new Runnable() {
//                @Override
//                public void run() {
//                    mqttCom.publish(TITLE+".HVACCOMMAND",msg);
//                }
//            });
//
//        }
//        catch(Exception e){
//            String s = e.getLocalizedMessage();
//        }
//    }

//    public void setMqttCom(MQTTCom mq)
//    {
//        mqttCom = mq;
//    }

    private class DHClickListener implements View.OnClickListener {

        @Override
        public void onClick(View view)
        {
            Button b = (Button) view;
            String buttonText = b.getText().toString();
            String buttonPrefix = buttonText.substring(0,3);
            switch(buttonText.substring(4))
            {
                case "Auto":
                    sendDHCommand(buttonPrefix, true, true);
                    b.setText(buttonPrefix+" On");
                    break;
                case "On":
                    sendDHCommand(buttonPrefix, true, false);
                    b.setText(buttonPrefix + " Off");
                    break;
                case "Off":
                    sendDHCommand(buttonPrefix, false, false);
                    b.setText(buttonPrefix + " Auto");
                    break;
                case "AOn":
                    sendDHCommand(buttonPrefix, true, false);
                    b.setText(buttonPrefix + " Off");
                    break;
                case "AOff":
                    sendDHCommand(buttonPrefix, true, true);
                    b.setText(buttonPrefix + " On");
                    break;
            }
        }

        private void sendDHCommand(String dhUnit, boolean manualMode, boolean onOffMode)
        {
            JsonObject jObj = new JsonObject();
            jObj.addProperty("device_name", dhUnit);
            jObj.addProperty("manual_mode", manualMode);
            jObj.addProperty("device_mode", onOffMode?1:0);
            MqttMessage msg = new MqttMessage(jObj.toString().getBytes(StandardCharsets.UTF_8));
            msg.setQos(1);
            msg.setRetained(false);
            outboundMessageQueue.add(new MainActivity.MMessage(TITLE+".HVACCOMMAND",msg));
//            try {
//                requireActivity().runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//                        //mqttCom.publish(TITLE+".HVACCOMMAND",msg);
//                        mqttService.publish(TITLE+".HVACCOMMAND",msg);
//                    }
//                });
//
//            }
//            catch(Exception e){
//                String s = e.getLocalizedMessage();
//            }
        }
    }

    private class ACClickListener implements View.OnClickListener {

        @Override
        public void onClick(View view)
        {
            Button b = (Button) view;
            String buttonText = b.getText().toString();
            String buttonPrefix = buttonText.substring(0,3);
            switch(buttonText.substring(4,7))
            {
                case "Aut":
                    sendACCommand(buttonPrefix, true, (byte)1);
                    b.setText(buttonPrefix+" Low");
                    break;
                case "Low":
                    sendACCommand(buttonPrefix, true, (byte)2);
                    b.setText(buttonPrefix + " High");
                    break;
                case "Hig":
                    sendACCommand(buttonPrefix, true, (byte)0);
                    b.setText(buttonPrefix + " Off");
                    break;
                case "Off":
                    sendACCommand(buttonPrefix, false, (byte)0);
                    b.setText(buttonPrefix + " Auto");
            }
        }

        private void sendACCommand(String dhUnit, boolean manualMode, byte mode)
        {
            JsonObject jObj = new JsonObject();
            jObj.addProperty("device_name", dhUnit);
            jObj.addProperty("manual_mode", manualMode);
            jObj.addProperty("device_mode", mode);
            MqttMessage msg = new MqttMessage(jObj.toString().getBytes(StandardCharsets.UTF_8));
            msg.setQos(1);
            msg.setRetained(false);
            outboundMessageQueue.add(new MainActivity.MMessage(TITLE+".HVACCOMMAND",msg));
        }
    }

    private class AllOffClickListener implements View.OnClickListener {

        @Override
        public void onClick(View view)
        {
            JsonArray jArray = new JsonArray();
            for(short i = 1; i <= 8; i++)
            {
                JsonObject jObj = new JsonObject();
                jObj.addProperty("device_name", "AC"+i);
                jObj.addProperty("manual_mode", true);
                jObj.addProperty("device_mode", 0);
                jArray.add(jObj);
                jObj = new JsonObject();
                jObj.addProperty("device_name", "DH"+i);
                jObj.addProperty("manual_mode", true);
                jObj.addProperty("device_mode", 0);
                jArray.add(jObj);
            }
            MqttMessage msg = new MqttMessage(jArray.toString().getBytes(StandardCharsets.UTF_8));
            msg.setQos(1);
            msg.setRetained(false);
            outboundMessageQueue.add(new MainActivity.MMessage(TITLE+".HVACCOMMAND",msg));
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle(R.string.app_name);
            builder.setMessage("All Off message submitted");
            //builder.setIcon(R.drawable.ic_launcher);
            builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    dialog.dismiss();


                }
            });
            AlertDialog alert = builder.create();
            alert.show();
        }

    }

    private class AllAutoClickListener implements View.OnClickListener {

        @Override
        public void onClick(View view)
        {
            JsonArray jArray = new JsonArray();
            for(short i = 1; i <= 8; i++)
            {
                JsonObject jObj = new JsonObject();
                jObj.addProperty("device_name", "AC"+i);
                jObj.addProperty("manual_mode", false);
                jObj.addProperty("device_mode", 0);
                jArray.add(jObj);
                jObj = new JsonObject();
                jObj.addProperty("device_name", "DH"+i);
                jObj.addProperty("manual_mode", false);
                jObj.addProperty("device_mode", 0);
                jArray.add(jObj);
            }
            MqttMessage msg = new MqttMessage(jArray.toString().getBytes(StandardCharsets.UTF_8));
            msg.setQos(1);
            msg.setRetained(false);
            outboundMessageQueue.add(new MainActivity.MMessage(TITLE+".HVACCOMMAND",msg));
            AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
            builder.setTitle(R.string.app_name);
            builder.setMessage("All Auto message submitted");
            //builder.setIcon(R.drawable.ic_launcher);
            builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int id) {
                    dialog.dismiss();


                }
            });
            AlertDialog alert = builder.create();
            alert.show();
        }

    }
}