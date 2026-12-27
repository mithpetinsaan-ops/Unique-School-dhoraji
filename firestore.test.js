const {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} = require('@firebase/rules-unit-testing');
const { readFileSync } = require('node:fs');
const { after, before, beforeEach, test } = require('node:test');

const PROJECT_ID = 'gen-lang-client-0225908241';
const RULES = readFileSync('firestore.rules', 'utf8');

let testEnv;

const pastTime = () => new Date(Date.now() - 1000);
const futureTime = () => new Date(Date.now() + 60_000);

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: RULES,
      host: '127.0.0.1',
      port: 8085,
    },
  });
});

beforeEach(async () => {
  await testEnv.clearFirestore();
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test('unauthenticated users cannot read or write any user profile or subcollection', async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection('users').doc('alice').get());
  await assertFails(
    unauth.collection('users').doc('alice').set({
      name: 'Alice',
      standard: 'ધોરણ ૧૦',
      medium: 'ગુજરાતી માધ્યમ',
      avatarSeed: 1,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
  await assertFails(
    unauth.collection('users').doc('alice').collection('bookmarks').limit(10).get()
  );
  await assertFails(unauth.collection('other').doc('doc1').get());
});

test('owner can create, read, update profile with denormalized counters and delete it', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const createdAt = pastTime();
  const profileRef = alice.collection('users').doc('alice');

  await assertSucceeds(
    profileRef.set({
      name: 'Aarav Patel',
      standard: 'ધોરણ ૧૦',
      medium: 'ગુજરાતી માધ્યમ',
      avatarSeed: 2,
      email: 'aarav@example.com',
      bookmarksCount: 3,
      quizResultsCount: 2,
      schedulesCount: 5,
      lastSyncedAt: pastTime(),
      createdAt,
      updatedAt: pastTime(),
    })
  );

  await assertSucceeds(profileRef.get());

  // Cannot list all users
  await assertFails(alice.collection('users').limit(10).get());

  // Valid update preserving createdAt
  await assertSucceeds(
    profileRef.update({
      name: 'Aarav K. Patel',
      bookmarksCount: 4,
      lastSyncedAt: pastTime(),
      updatedAt: pastTime(),
    })
  );

  // Reject negative counter
  await assertFails(
    profileRef.update({
      bookmarksCount: -1,
      updatedAt: pastTime(),
    })
  );

  // Reject oversized counter
  await assertFails(
    profileRef.update({
      quizResultsCount: 100001,
      updatedAt: pastTime(),
    })
  );

  // Reject invalid email format
  await assertFails(
    profileRef.update({
      email: 'not-an-email',
      updatedAt: pastTime(),
    })
  );

  // Invalid update changing createdAt
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 5000),
      updatedAt: pastTime(),
    })
  );

  // Invalid future lastSyncedAt rejected
  await assertFails(
    profileRef.update({
      lastSyncedAt: futureTime(),
      updatedAt: pastTime(),
    })
  );

  await assertSucceeds(profileRef.delete());
});

test('cross-user access is strictly denied across profile and subcollections', async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection('users').doc('alice').set({
      name: 'Alice',
      standard: 'ધોરણ ૧૦',
      medium: 'ગુજરાતી માધ્યમ',
      avatarSeed: 1,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    });
    await db.collection('users').doc('alice').collection('bookmarks').doc('bm_1').set({
      subject: 'ગણિત',
      chapterName: 'વાસ્તવિક સંખ્યાઓ',
      topicName: 'યુક્લિડ',
      timestampMs: 12345,
      createdAt: pastTime(),
      updatedAt: pastTime(),
    });
  });

  const bob = testEnv.authenticatedContext('bob').firestore();
  await assertFails(bob.collection('users').doc('alice').get());
  await assertFails(bob.collection('users').doc('alice').collection('bookmarks').limit(10).get());
  await assertFails(
    bob.collection('users').doc('alice').collection('bookmarks').doc('bm_1').delete()
  );
  await assertFails(
    bob.collection('users').doc('alice').collection('bookmarks').doc('bm_1').get()
  );
});

test('subcollection list queries must be bounded (limit <= 200)', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bmCol = alice.collection('users').doc('alice').collection('bookmarks');
  const qzCol = alice.collection('users').doc('alice').collection('quizResults');
  const schCol = alice.collection('users').doc('alice').collection('schedules');

  // Unbounded list queries denied
  await assertFails(bmCol.get());
  await assertFails(qzCol.get());
  await assertFails(schCol.get());

  // Oversized limit (> 200) denied
  await assertFails(bmCol.limit(201).get());
  await assertFails(qzCol.limit(500).get());
  await assertFails(schCol.limit(250).get());

  // Bounded queries allowed (matching repository pagination)
  await assertSucceeds(bmCol.orderBy('timestampMs', 'desc').limit(100).get());
  await assertSucceeds(bmCol.where('subject', '==', 'ગણિત').orderBy('timestampMs', 'desc').limit(50).get());
  await assertSucceeds(qzCol.where('subject', '==', 'વિજ્ઞાન').orderBy('timestampMs', 'desc').limit(50).get());
  await assertSucceeds(schCol.where('dayOfWeek', '==', 'સોમ').orderBy('timeSlot', 'asc').limit(50).get());
  await assertSucceeds(schCol.limit(200).get());
});

test('bookmarks, quizResults, and schedules validate exact schema and bounds', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const createdAt = pastTime();

  // Valid bookmark (no 'id' field in body)
  const bmRef = alice.collection('users').doc('alice').collection('bookmarks').doc('bm_1');
  await assertSucceeds(
    bmRef.set({
      subject: 'ગણિત',
      chapterName: 'બહુપદીઓ',
      topicName: 'શૂન્યોનો સરવાળો',
      timestampMs: 1000,
      createdAt,
      updatedAt: pastTime(),
    })
  );

  // Reject unexpected 'id' field
  await assertFails(
    alice.collection('users').doc('alice').collection('bookmarks').doc('bm_2').set({
      id: 'bm_2',
      subject: 'ગણિત',
      chapterName: 'બહુપદીઓ',
      topicName: 'શૂન્યો',
      timestampMs: 1000,
      createdAt,
      updatedAt: pastTime(),
    })
  );

  // Reject out-of-range timestampMs (past year 2100)
  await assertFails(
    alice.collection('users').doc('alice').collection('bookmarks').doc('bm_3').set({
      subject: 'ગણિત',
      chapterName: 'બહુપદીઓ',
      topicName: 'શૂન્યો',
      timestampMs: 5000000000000,
      createdAt,
      updatedAt: pastTime(),
    })
  );

  // Valid quiz result
  await assertSucceeds(
    alice.collection('users').doc('alice').collection('quizResults').doc('quiz_1').set({
      subject: 'વિજ્ઞાન',
      quizTitle: 'પ્રકરણ ૧ કસોટી',
      score: 9,
      totalQuestions: 10,
      timestampMs: 2000,
      createdAt,
      updatedAt: pastTime(),
    })
  );

  // Reject score > totalQuestions
  await assertFails(
    alice.collection('users').doc('alice').collection('quizResults').doc('quiz_2').set({
      subject: 'વિજ્ઞાન',
      quizTitle: 'અમાન્ય કસોટી',
      score: 12,
      totalQuestions: 10,
      timestampMs: 2000,
      createdAt,
      updatedAt: pastTime(),
    })
  );

  // Valid schedule item (uses 'completed', not 'isCompleted')
  const schRef = alice.collection('users').doc('alice').collection('schedules').doc('sch_1');
  await assertSucceeds(
    schRef.set({
      subject: 'ગણિત',
      timeSlot: 'સવારે 7:00 - 8:00',
      taskDescription: 'સ્વાધ્યાય ૧.૧ પૂર્ણ કરવો',
      completed: false,
      dayOfWeek: 'સોમ',
      createdAt,
      updatedAt: pastTime(),
    })
  );

  await assertSucceeds(
    schRef.update({
      completed: true,
      updatedAt: pastTime(),
    })
  );

  // Reject invalid boolean type
  await assertFails(
    schRef.update({
      completed: 'yes',
      updatedAt: pastTime(),
    })
  );

  // Batch write succeeds atomically for owner
  const batch = alice.batch();
  batch.set(alice.collection('users').doc('alice').collection('bookmarks').doc('bm_batch_1'), {
    subject: 'ગણિત',
    chapterName: 'ત્રિકોણ',
    topicName: 'પાયથાગોરસ',
    timestampMs: 3000,
    createdAt: pastTime(),
    updatedAt: pastTime(),
  });
  batch.set(alice.collection('users').doc('alice').collection('schedules').doc('sch_batch_1'), {
    subject: 'વિજ્ઞાન',
    timeSlot: 'સાંજે 6:00 - 7:00',
    taskDescription: 'આવર્ત કોષ્ટક વાંચવું',
    completed: false,
    dayOfWeek: 'મંગળ',
    createdAt: pastTime(),
    updatedAt: pastTime(),
  });
  await assertSucceeds(batch.commit());
});

test('lectureProgress and doubtMessages enforce ownership, bounded queries, and strict schemas', async () => {
  const alice = testEnv.authenticatedContext('alice').firestore();
  const bob = testEnv.authenticatedContext('bob').firestore();
  const createdAt = pastTime();

  const lpRef = alice.collection('users').doc('alice').collection('lectureProgress').doc('lp_1');
  await assertSucceeds(
    lpRef.set({
      subjectId: 'math',
      chapterId: 'math_ch1',
      chapterTitle: 'વાસ્તવિક સંખ્યાઓ',
      courseModeId: 'full_chapter',
      episodeIndex: 0,
      positionSec: 120,
      noteText: 'મહત્વનું સૂત્ર',
      completed: true,
      createdAt,
      updatedAt: pastTime(),
    })
  );
  await assertSucceeds(
    alice.collection('users').doc('alice').collection('lectureProgress').limit(50).get()
  );
  await assertFails(
    alice.collection('users').doc('alice').collection('lectureProgress').get()
  );
  await assertFails(
    bob.collection('users').doc('alice').collection('lectureProgress').doc('lp_1').get()
  );
  await assertFails(
    alice.collection('users').doc('alice').collection('lectureProgress').doc('lp_bad').set({
      subjectId: 'math',
      chapterId: 'math_ch1',
      chapterTitle: 'test',
      courseModeId: 'full_chapter',
      episodeIndex: -1,
      positionSec: 10,
      noteText: '',
      completed: false,
      createdAt,
      updatedAt: pastTime(),
    })
  );

  const dmRef = alice.collection('users').doc('alice').collection('doubtMessages').doc('dm_1');
  await assertSucceeds(
    dmRef.set({
      sender: 'User',
      message: 'પાયથાગોરસ પ્રમેય સમજાવો',
      timestampMs: 5000,
      createdAt,
      updatedAt: pastTime(),
    })
  );
  await assertFails(
    alice.collection('users').doc('alice').collection('doubtMessages').doc('dm_bad').set({
      sender: 'Admin',
      message: 'Invalid sender',
      timestampMs: 5000,
      createdAt,
      updatedAt: pastTime(),
    })
  );
  await assertFails(
    bob.collection('users').doc('alice').collection('doubtMessages').limit(10).get()
  );
});
