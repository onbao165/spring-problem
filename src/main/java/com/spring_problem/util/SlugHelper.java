package com.spring_problem.util;

import java.util.regex.Pattern;

public class SlugHelper {
    private static final String SPECIAL_CHARS = "àáäâãåăæąçćčđďèéěėëêęğǵḧìíïîįłḿǹńňñòóöôœøṕŕřßşśšșťțùúüûǘůűūųẃẍÿýźžż·/_,:;";
    private static final String REPLACEMENT_CHARS = "aaaaaaaaacccddeeeeeeegghiiiiilmnnnnooooooprrsssssttuuuuuuuuuwxyyzzz------";

    private static final Pattern VIETNAMESE_A = Pattern.compile("[áàảạãăắằẳẵặâấầẩẫậ]", Pattern.CASE_INSENSITIVE);
    private static final Pattern VIETNAMESE_E = Pattern.compile("[éèẻẽẹêếềểễệ]", Pattern.CASE_INSENSITIVE);
    private static final Pattern VIETNAMESE_I = Pattern.compile("[íìỉĩị]", Pattern.CASE_INSENSITIVE);
    private static final Pattern VIETNAMESE_O = Pattern.compile("[óòỏõọôốồổỗộơớờởỡợ]", Pattern.CASE_INSENSITIVE);
    private static final Pattern VIETNAMESE_U = Pattern.compile("[úùủũụưứừửữự]", Pattern.CASE_INSENSITIVE);
    private static final Pattern VIETNAMESE_Y = Pattern.compile("[ýỳỷỹỵ]", Pattern.CASE_INSENSITIVE);
    private static final Pattern VIETNAMESE_D = Pattern.compile("[đĐ]", Pattern.CASE_INSENSITIVE);
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");
    private static final Pattern NON_WORD = Pattern.compile("[^\\w\\-]+");
    private static final Pattern MULTIPLE_HYPHEN = Pattern.compile("--+");

    public static String generateSlug(String text) {
        if (text == null || text.isEmpty()) return "";

        String slug = text.toLowerCase();

        // Replace Vietnamese characters
        slug = VIETNAMESE_A.matcher(slug).replaceAll("a");
        slug = VIETNAMESE_E.matcher(slug).replaceAll("e");
        slug = VIETNAMESE_I.matcher(slug).replaceAll("i");
        slug = VIETNAMESE_O.matcher(slug).replaceAll("o");
        slug = VIETNAMESE_U.matcher(slug).replaceAll("u");
        slug = VIETNAMESE_Y.matcher(slug).replaceAll("y");
        slug = VIETNAMESE_D.matcher(slug).replaceAll("d");

        // Replace whitespace with hyphen
        slug = WHITESPACE.matcher(slug).replaceAll("-");

        // Replace special characters
        for (int i = 0; i < SPECIAL_CHARS.length(); i++) {
            slug = slug.replace(SPECIAL_CHARS.charAt(i), REPLACEMENT_CHARS.charAt(i));
        }

        // Replace ampersand with 'and'
        slug = slug.replace("&", "-and-");

        // Remove non-word characters
        slug = NON_WORD.matcher(slug).replaceAll("");

        // Replace multiple hyphens with single hyphen
        slug = MULTIPLE_HYPHEN.matcher(slug).replaceAll("-");

        // Trim hyphens from start and end
        slug = slug.replaceAll("^-+", "").replaceAll("-+$", "");

        return slug;
    }

    public static boolean isValidSlug(String slug) {
        if (slug == null || slug.isEmpty()) return false;
        // Only lowercase letters, numbers, and single hyphens between words
        return slug.matches("^[a-z0-9]+(-[a-z0-9]+)*$");
    }
}
