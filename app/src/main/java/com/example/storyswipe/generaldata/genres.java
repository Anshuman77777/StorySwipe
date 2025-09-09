package com.example.storyswipe.generaldata;

import java.util.ArrayList;
/*

Fiction---

Horror
Literary Fiction
Historical Fiction
Science Fiction
Fantasy
Mystery/Thriller
Romance

Non-Fiction-----

Biography/Autobiography
Self-Help
Health & Wellness
Business
Travel
True Crime

Poetry-----

Contemporary Poetry
Classic Poetry

Young Adult (YA)----

Dystopian
Coming-of-Age


Essays------

Personal Essays
Critical Essays

miscellaneous--

Blogs
 Confessions
 Opinions
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class genres {
    private static ArrayList<String> fiction = new ArrayList<>(Arrays.asList("Horror", "Literary", "Historical", "Science", "Fantasy", "Thriller", "Romance"));
    private static ArrayList<String> nonFiction = new ArrayList<>(Arrays.asList("Biography", "Self-Help", "Health & Wellness", "Business", "Travel","Philosophy" ,"Other"));
    private static ArrayList<String> youngAdult = new ArrayList<>(Arrays.asList("Dystopian", "Coming-of-Age"));
    private static ArrayList<String> essays = new ArrayList<>(Arrays.asList("Personal", "Critical"));
    private static ArrayList<String> miscellaneous = new ArrayList<>(Arrays.asList("Blogs", "Confessions", "Opinions"));

    // Getter methods
    public ArrayList<String> getFiction() {
        return fiction;
    }

    public ArrayList<String> getNonFiction() {
        return nonFiction;
    }

    public ArrayList<String> getYoungAdult() {
        return youngAdult;
    }

    public ArrayList<String> getEssays() {
        return essays;
    }

    public ArrayList<String> getMiscellaneous() {
        return miscellaneous;
    }
    public static HashMap<String,ArrayList<String>> getGenres()
    {
        HashMap<String,ArrayList<String>> Genres=new HashMap<>();
      //  Genres.put("FICTION",fiction);
        Genres.put("NON-FICTION",nonFiction);
     //   Genres.put("YOUNG ADULT",youngAdult);
       // Genres.put("ESSAYS",essays);
       // Genres.put("MISCELLANEOUS",miscellaneous);

        return Genres;
    }
}

