-- Seed Problems
INSERT INTO problems (id, title, slug, description, difficulty, tags, constraints, time_limit_ms, memory_limit_kb)
VALUES
(1, 'Two Sum', 'two-sum', 
'Given an array of integers `nums` and an integer `target`, return indices of the two numbers such that they add up to `target`.

You may assume that each input would have exactly one solution, and you may not use the same element twice. You can return the answer in any order.',
'EASY', 'Array, Hash Table', 
'2 <= nums.length <= 10^4
-10^9 <= nums[i] <= 10^9
-10^9 <= target <= 10^9
Only one valid answer exists.', 2000, 262144),

(2, 'Valid Parentheses', 'valid-parentheses',
'Given a string `s` containing just the characters `(`, `)`, `{`, `}`, `[` and `]`, determine if the input string is valid.

An input string is valid if:
1. Open brackets must be closed by the same type of brackets.
2. Open brackets must be closed in the correct order.
3. Every close bracket has a corresponding open bracket of the same type.',
'EASY', 'String, Stack',
'1 <= s.length <= 10^4
`s` consists of parentheses only `()[]{}`.', 2000, 262144),

(3, 'Maximum Subarray', 'maximum-subarray',
'Given an integer array `nums`, find the subarray with the largest sum, and return its sum.

A subarray is a contiguous non-empty sequence of elements within an array.',
'MEDIUM', 'Array, Dynamic Programming',
'1 <= nums.length <= 10^5
-10^4 <= nums[i] <= 10^4', 2000, 262144),

(4, 'Binary Search', 'binary-search',
'Given an array of integers `nums` which is sorted in ascending order, and an integer `target`, write a function to search `target` in `nums`. If `target` exists, then return its index. Otherwise, return `-1`.

You must write an algorithm with `O(log n)` runtime complexity.',
'EASY', 'Array, Binary Search',
'1 <= nums.length <= 10^4
-10^4 < nums[i], target < 10^4
All the integers in `nums` are unique.
`nums` is sorted in ascending order.', 2000, 262144),

(5, 'Best Time to Buy and Sell Stock', 'best-time-to-buy-and-sell-stock',
'You are given an array `prices` where `prices[i]` is the price of a given stock on the `i`-th day.

You want to maximize your profit by choosing a single day to buy one stock and choosing a different day in the future to sell that stock.

Return the maximum profit you can achieve from this transaction. If you cannot achieve any profit, return `0`.',
'EASY', 'Array, Dynamic Programming',
'1 <= prices.length <= 10^5
0 <= prices[i] <= 10^4', 2000, 262144),

(6, 'Climbing Stairs', 'climbing-stairs',
'You are climbing a staircase. It takes `n` steps to reach the top.

Each time you can either climb `1` or `2` steps. In how many distinct ways can you climb to the top?',
'EASY', 'Math, Dynamic Programming',
'1 <= n <= 45', 2000, 262144),

(7, 'Container With Most Water', 'container-with-most-water',
'You are given an integer array `height` of length `n`. There are `n` vertical lines drawn such that the two endpoints of the `i`-th line are `(i, 0)` and `(i, height[i])`.

Find two lines that together with the x-axis form a container, such that the container contains the most water.

Return the maximum amount of water a container can store.',
'MEDIUM', 'Array, Two Pointers',
'n == height.length
2 <= n <= 10^5
0 <= height[i] <= 10^4', 2000, 262144),

(8, 'Longest Substring Without Repeating Characters', 'longest-substring-without-repeating-characters',
'Given a string `s`, find the length of the longest substring without repeating characters.',
'MEDIUM', 'String, Sliding Window',
'0 <= s.length <= 5 * 10^4
`s` consists of English letters, digits, symbols and spaces.', 2000, 262144);

-- Seed Test Cases for Two Sum (Problem 1)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(1, '4 9\n2 7 11 15', '0 1', TRUE, FALSE, 1),
(1, '3 6\n3 2 4', '1 2', TRUE, FALSE, 2),
(1, '2 6\n3 3', '0 1', TRUE, FALSE, 3),
(1, '4 -8\n-3 -5 2 4', '0 1', FALSE, TRUE, 4),
(1, '5 100\n10 20 30 40 60', '3 4', FALSE, TRUE, 5);

-- Seed Test Cases for Valid Parentheses (Problem 2)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(2, '()', 'true', TRUE, FALSE, 1),
(2, '()[]{}', 'true', TRUE, FALSE, 2),
(2, '(]', 'false', TRUE, FALSE, 3),
(2, '([)]', 'false', FALSE, TRUE, 4),
(2, '{[]}', 'true', FALSE, TRUE, 5),
(2, '((((((', 'false', FALSE, TRUE, 6);

-- Seed Test Cases for Maximum Subarray (Problem 3)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(3, '9\n-2 1 -3 4 -1 2 1 -5 4', '6', TRUE, FALSE, 1),
(3, '1\n1', '1', TRUE, FALSE, 2),
(3, '5\n5 4 -1 7 8', '23', TRUE, FALSE, 3),
(3, '4\n-5 -2 -8 -1', '-1', FALSE, TRUE, 4),
(3, '6\n-2 3 -1 4 -3 5', '8', FALSE, TRUE, 5);

-- Seed Test Cases for Binary Search (Problem 4)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(4, '6 9\n-1 0 3 5 9 12', '4', TRUE, FALSE, 1),
(4, '6 2\n-1 0 3 5 9 12', '-1', TRUE, FALSE, 2),
(4, '1 5\n5', '0', FALSE, TRUE, 3),
(4, '1 3\n5', '-1', FALSE, TRUE, 4),
(4, '5 1\n1 2 3 4 5', '0', FALSE, TRUE, 5),
(4, '5 5\n1 2 3 4 5', '4', FALSE, TRUE, 6);

-- Seed Test Cases for Best Time to Buy and Sell Stock (Problem 5)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(5, '6\n7 1 5 3 6 4', '5', TRUE, FALSE, 1),
(5, '5\n7 6 4 3 1', '0', TRUE, FALSE, 2),
(5, '2\n2 4', '2', FALSE, TRUE, 3),
(5, '4\n1 2 3 4', '3', FALSE, TRUE, 4),
(5, '4\n3 3 3 3', '0', FALSE, TRUE, 5);

-- Seed Test Cases for Climbing Stairs (Problem 6)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(6, '2', '2', TRUE, FALSE, 1),
(6, '3', '3', TRUE, FALSE, 2),
(6, '1', '1', FALSE, TRUE, 3),
(6, '4', '5', FALSE, TRUE, 4),
(6, '10', '89', FALSE, TRUE, 5);

-- Seed Test Cases for Container With Most Water (Problem 7)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(7, '9\n1 8 6 2 5 4 8 3 7', '49', TRUE, FALSE, 1),
(7, '2\n1 1', '1', TRUE, FALSE, 2),
(7, '5\n4 3 2 1 4', '16', FALSE, TRUE, 3),
(7, '5\n1 2 1 2 1', '4', FALSE, TRUE, 4),
(7, '6\n2 3 10 5 7 8', '24', FALSE, TRUE, 5);

-- Seed Test Cases for Longest Substring Without Repeating Characters (Problem 8)
INSERT INTO test_cases (problem_id, input, expected_output, is_sample, is_hidden, order_index) VALUES
(8, 'abcabcbb', '3', TRUE, FALSE, 1),
(8, 'bbbbb', '1', TRUE, FALSE, 2),
(8, 'pwwkew', '3', TRUE, FALSE, 3),
(8, 'a', '1', FALSE, TRUE, 4),
(8, 'abcdef', '6', FALSE, TRUE, 5);
