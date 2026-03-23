package com.crafthydro.dudetech.ui.main;

import android.content.Context;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.crafthydro.dudetech.MainActivity;
import com.crafthydro.dudetech.RoomSettingsFragment;

import java.util.LinkedList;

/**
 * A [FragmentPagerAdapter] that returns a fragment corresponding to
 * one of the sections/tabs/pages.
 */
public class SectionsPagerAdapter extends FragmentPagerAdapter {

    //private static final int[] TAB_TITLES = new int[]{R.string.tab_text_1, R.string.tab_text_2};
    private final Context mContext;
    LinkedList<Fragment> fragments;

    public SectionsPagerAdapter(Context context, FragmentManager fm) {
        super(fm);
        mContext = context;
        fragments = new LinkedList<Fragment>();
    }

    public void addFragment(String title, String topic, LinkedList<MainActivity.MMessage> outboundMessageQueue)
    {
        Fragment f = new RoomSettingsFragment(title, topic, outboundMessageQueue);
        fragments.add(f);
    }

    public void repositionLast(int pos)
    {
        for(int i = fragments.size() - 1; i > pos; i--)
        {
            while(!fragments.get(i).isAdded()){}
            swapFragments((RoomSettingsFragment) fragments.get(i), (RoomSettingsFragment) fragments.get(i-1));
        }
    }

    @Override
    public Fragment getItem(int position) {
        // getItem is called to instantiate the fragment for the given page.
        // Return a PlaceholderFragment (defined as a static inner class below).
        if(fragments.size() < position - 1) return null;
        else return fragments.get(position);
    }

    @Nullable
    @Override
    public CharSequence getPageTitle(int position) {

        return ((RoomSettingsFragment)fragments.get(position)).getTitle();
    }

    @Override
    public int getCount() {
        return fragments.size();
    }

    public void populate(String s, int pos)
    {
        RoomSettingsFragment f = (RoomSettingsFragment)fragments.get(pos);
        f.populate(s);
    }

    private void swapFragments(RoomSettingsFragment f1, RoomSettingsFragment f2) {
        //buffer variables
        String tTitle = f1.getTitle();
        String tTopic = f1.getTopic();
        String tLightsOn = f1.getLightsOnTime();
        String tLightsOff = f1.getLightsOffTime();
        float tDayTemp = f1.getDayTemp();
        float tDayRH = f1.getDayRH();
        float tNightTemp = f1.getNightTemp();
        float tNightRH = f1.getNightRH();

        f1.setTitle(f2.getTitle());
        f1.setTopic(f2.getTopic());
        //f1.setLightsOnTime(f2.getLightsOnTime());
        //f1.setLightsOffTime(f2.getLightsOffTime());
        f1.setDayRH(f2.getDayRH());
        f1.setNightRH(f2.getNightRH());
        f1.setDayTemp(f2.getDayTemp());
        f1.setNightTemp(f2.getNightTemp());

        f1.setTitle(tTitle);
        f1.setTopic(tTopic);
        //f1.setLightsOnTime(tLightsOn);
        //f1.setLightsOffTime(tLightsOff);
        f1.setDayRH(tDayRH);
        f1.setNightRH(tNightRH);
        f1.setDayTemp(tDayTemp);
        f1.setDayRH(tDayRH);
    }
}