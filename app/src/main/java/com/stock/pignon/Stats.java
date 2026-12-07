package com.stock.pignon;


import android.os.Environment;
import android.util.Log;
import android.widget.TextView;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;


import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import java.util.Locale;

public class Stats {
    private int totalWeight = 0;
    private static final String TAG = "WeigthStats"; // For readable logs
    private static final String EXTERNAL_DIR = Config.EXTERNAL_DIR_NAME;
    private static final String STOCK_FILE = Config.OUTPUT_JSON_NAME;
    private static List<Category> cachedCategories = new ArrayList<>();
    private static List<Item> cachedGlobals = new ArrayList<>();

    private static List<StockItem> cachedStock = new ArrayList<>();
    private List<Item> CachedGlobals;
    private List<Category> CachedCategory;
    private TextView weightDisplay;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());


    public  Stats(List<Item> getCachedGlobals, List<Category> CachedCategory,TextView weightDisplay)
    {
    this.CachedGlobals=getCachedGlobals;
    this.CachedCategory=CachedCategory;
    this.weightDisplay=weightDisplay;
    }

    public static class StockItem {
        String date;
        String name;
        int qty;
    }

    public int getTotalWeight()
    {
        return totalWeight;
    }

    public void updateUI()
    {
        String text ="  Poids total réutilisé en 2026 : " + this.getTotalWeight() / 1000+ ","+ this.getTotalWeight() % 1000 /10 + " kg" ;
        uiHandler.post(new Runnable()
        {
            @Override
            public void run()
            {
                weightDisplay.setText(text);
            }
    });
    }
    public void ReadStockJson()
    {
        File dir = new File(Environment.getExternalStorageDirectory(), EXTERNAL_DIR);
        File jsonFile = new File(dir, STOCK_FILE);

        if (!jsonFile.exists()) {
            Log.e(TAG, "File doesn't exist : " + jsonFile.getAbsolutePath());
            return;
        }

        try (FileInputStream fis = new FileInputStream(jsonFile);
             InputStreamReader reader = new InputStreamReader(fis, "UTF-8")) {

            // From json to java object
            Gson gson = new Gson();
            Stats.StockItem[] wrapper = gson.fromJson(reader, StockItem[].class);
            // Internal class needed for Gson
            if (wrapper != null)
            {
                cachedStock.addAll(Arrays.asList(wrapper));
            }
        } catch (java.io.FileNotFoundException e) {
            Log.e(TAG, "Can't find file", e);
        } catch (java.io.IOException e) {
            Log.e(TAG, "Read error (I/O)", e);
        } catch (Exception e) {
            Log.e(TAG, "Parsing JSON error", e);
        }
    }

    public void AddWeight(int weight)
    {
        this.totalWeight+=weight;
        updateUI();
    }

    public void AddWeight(String ObjectName,int Quantity)
    {

        Log.e(TAG, "Adding Weight of " + ObjectName + ",  Quantity : " +Quantity);

        for (Item it :  CachedGlobals )
        {
            if (Objects.equals(ObjectName, it.getName()))
            {
                this.totalWeight+=it.getWeight()*Quantity;
                updateUI();
                return;
            }
        }
        for(Category cat :CachedCategory)
        {
            for(Item it : cat.getItems())
            {
                if (Objects.equals(ObjectName, it.getName()))
                {
                    this.totalWeight+=it.getWeight()*Quantity;
                    updateUI();
                    return;
                }
            }
        }
        Log.e(TAG, "Item not found !!");
        Log.e(TAG, "Total Weight Now : "+this.totalWeight);
    }

    public void AddWeight(StockItem item)
    {
        Log.e(TAG, "Adding Weight of " + item.name + ",  Quantity : " + item.qty);

        for (Item it :  CachedGlobals )
        {
            if (Objects.equals(item.name, it.getName()))
            {
                this.totalWeight+=it.getWeight()*item.qty;
                updateUI();
                return;
            }
        }
        for(Category cat :CachedCategory)
        {
            for(Item it : cat.getItems())
            {
                if (Objects.equals(item.name, it.getName()))
                {
                    this.totalWeight+=it.getWeight()*item.qty;
                    updateUI();
                    return;
                }
            }
        }
            Log.e(TAG, "Item not found !!");
    }
    public void AddAllWeightFromJson()
    {
        ReadStockJson();

    for (StockItem item : cachedStock)
        {
            AddWeight(item);
        }
        Log.e(TAG, "Total Weight : "+this.totalWeight);
        updateUI();
    }
}



