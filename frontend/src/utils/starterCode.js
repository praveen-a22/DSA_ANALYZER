export const getStarterCode = (language = 'CPP', problemTitle = '') => {
  if (language === 'CPP') {
    return `// Problem: ${problemTitle || 'DSA Problem'}
// Language: C++ (GCC 14 / C++20)

#include <iostream>
#include <vector>
#include <string>
#include <algorithm>
#include <unordered_map>
#include <unordered_set>

using namespace std;

int main() {
    // Fast I/O
    ios_base::sync_with_stdio(false);
    cin.tie(NULL);

    // Read input from standard input
    // Implement your algorithm here

    return 0;
}
`;
  }

  if (language === 'JAVA') {
    return `// Problem: ${problemTitle || 'DSA Problem'}
// Language: Java (OpenJDK 21)

import java.io.*;
import java.util.*;

public class Main {
    public static void main(String[] args) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        // Implement your algorithm here
    }
}
`;
  }

  if (language === 'PYTHON') {
    return `# Problem: ${problemTitle || 'DSA Problem'}
# Language: Python 3.12

import sys

def main():
    input_data = sys.stdin.read().split()
    if not input_data:
        return
    # Implement your algorithm here

if __name__ == '__main__':
    main()
`;
  }

  return '';
};
