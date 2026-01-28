// Quiz questions data
const quizData = [
    {
        question: "What does HTML stand for?",
        options: [
            "Hyper Text Markup Language",
            "High Tech Modern Language",
            "Home Tool Markup Language",
            "Hyperlinks and Text Markup Language"
        ],
        correct: 0
    },
    {
        question: "Which CSS property is used to change text color?",
        options: [
            "text-color",
            "font-color",
            "color",
            "text-style"
        ],
        correct: 2
    },
    {
        question: "What is the correct syntax for referring to an external JavaScript file?",
        options: [
            "<script href='script.js'>",
            "<script name='script.js'>",
            "<script src='script.js'>",
            "<script file='script.js'>"
        ],
        correct: 2
    },
    {
        question: "Which HTML tag is used to define an internal style sheet?",
        options: [
            "<style>",
            "<css>",
            "<script>",
            "<link>"
        ],
        correct: 0
    },
    {
        question: "Which JavaScript method is used to write into an HTML element?",
        options: [
            "document.write()",
            "document.innerHTML()",
            "element.innerHTML",
            "console.log()"
        ],
        correct: 2
    },
    {
        question: "What does CSS stand for?",
        options: [
            "Computer Style Sheets",
            "Cascading Style Sheets",
            "Creative Style Sheets",
            "Colorful Style Sheets"
        ],
        correct: 1
    },
    {
        question: "Which HTML attribute is used to define inline styles?",
        options: [
            "class",
            "style",
            "styles",
            "font"
        ],
        correct: 1
    },
    {
        question: "What is the correct way to create a function in JavaScript?",
        options: [
            "function myFunction()",
            "function:myFunction()",
            "create myFunction()",
            "function = myFunction()"
        ],
        correct: 0
    },
    {
        question: "Which operator is used to assign a value to a variable in JavaScript?",
        options: [
            "*",
            "-",
            "=",
            "x"
        ],
        correct: 2
    },
    {
        question: "How do you create a comment in JavaScript?",
        options: [
            "<!-- This is a comment -->",
            "// This is a comment",
            "' This is a comment",
            "/* This is a comment"
        ],
        correct: 1
    }
];

// State variables
let currentQuestion = 0;
let userAnswers = new Array(quizData.length).fill(null);
let score = 0;

// DOM elements
const questionText = document.getElementById('question-text');
const optionsContainer = document.getElementById('options-container');
const prevBtn = document.getElementById('prev-btn');
const nextBtn = document.getElementById('next-btn');
const submitBtn = document.getElementById('submit-btn');
const currentQuestionSpan = document.getElementById('current-question');
const totalQuestionsSpan = document.getElementById('total-questions');
const progress = document.getElementById('progress');
const quizBody = document.getElementById('quiz-body');
const resultContainer = document.getElementById('result-container');
const restartBtn = document.getElementById('restart-btn');

// Initialize quiz
function initQuiz() {
    totalQuestionsSpan.textContent = quizData.length;
    document.getElementById('total-questions-result').textContent = quizData.length;
    loadQuestion();
    updateProgress();
}

// Load current question
function loadQuestion() {
    const current = quizData[currentQuestion];
    questionText.textContent = current.question;
    optionsContainer.innerHTML = '';

    current.options.forEach((option, index) => {
        const optionDiv = document.createElement('div');
        optionDiv.classList.add('option');
        optionDiv.textContent = option;
        
        if (userAnswers[currentQuestion] === index) {
            optionDiv.classList.add('selected');
        }

        optionDiv.addEventListener('click', () => selectOption(index));
        optionsContainer.appendChild(optionDiv);
    });

    currentQuestionSpan.textContent = currentQuestion + 1;
    updateButtons();
}

// Select an option
function selectOption(index) {
    userAnswers[currentQuestion] = index;
    const options = document.querySelectorAll('.option');
    options.forEach((opt, i) => {
        opt.classList.remove('selected');
        if (i === index) {
            opt.classList.add('selected');
        }
    });
}

// Update button states
function updateButtons() {
    prevBtn.disabled = currentQuestion === 0;
    
    if (currentQuestion === quizData.length - 1) {
        nextBtn.style.display = 'none';
        submitBtn.style.display = 'block';
    } else {
        nextBtn.style.display = 'block';
        submitBtn.style.display = 'none';
    }
}

// Update progress bar
function updateProgress() {
    const progressPercent = ((currentQuestion + 1) / quizData.length) * 100;
    progress.style.width = progressPercent + '%';
}

// Navigate to next question
function nextQuestion() {
    if (currentQuestion < quizData.length - 1) {
        currentQuestion++;
        loadQuestion();
        updateProgress();
    }
}

// Navigate to previous question
function prevQuestion() {
    if (currentQuestion > 0) {
        currentQuestion--;
        loadQuestion();
        updateProgress();
    }
}

// Calculate and display results
function submitQuiz() {
    score = 0;
    quizData.forEach((question, index) => {
        if (userAnswers[index] === question.correct) {
            score++;
        }
    });

    const percentage = ((score / quizData.length) * 100).toFixed(2);
    
    document.getElementById('score').textContent = score;
    document.getElementById('correct-answers').textContent = score;
    document.getElementById('percentage').textContent = percentage;

    quizBody.style.display = 'none';
    document.querySelector('.quiz-footer').style.display = 'none';
    resultContainer.style.display = 'block';

    // Send results to PHP
    sendResultsToPHP(score, percentage);
}

// Send results to PHP backend
function sendResultsToPHP(score, percentage) {
    const formData = new FormData();
    formData.append('score', score);
    formData.append('total', quizData.length);
    formData.append('percentage', percentage);
    formData.append('answers', JSON.stringify(userAnswers));

    fetch('result.php', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(data => {
        console.log('Results saved:', data);
    })
    .catch(error => {
        console.error('Error saving results:', error);
    });
}

// Restart quiz
function restartQuiz() {
    currentQuestion = 0;
    userAnswers = new Array(quizData.length).fill(null);
    score = 0;
    
    quizBody.style.display = 'block';
    document.querySelector('.quiz-footer').style.display = 'flex';
    resultContainer.style.display = 'none';
    
    initQuiz();
}

// Event listeners
nextBtn.addEventListener('click', nextQuestion);
prevBtn.addEventListener('click', prevQuestion);
submitBtn.addEventListener('click', submitQuiz);
restartBtn.addEventListener('click', restartQuiz);

// Initialize on page load
initQuiz();
