# KorGoranBackend
The aggregated services of KörGöran

# Building

Built using maven, to build successfully, the follow Environment Variables needs to be defined.

$DB_PWD : Password to the database defined in several applications.properties
$AUTH_KEY : used by the frontend and backend to "Authenticate" the services to each other, can just be left empty,
            but at the very least needs to be defined as an empty string minimum.
$RANDOM_SPONSOR : Used by screen-queue. If enabled, will result in the screen managers rolling for a chance that an
            image slot will be occupied by a sponsor picture, even if a user picture was available.
$FIREBASE_PKEY : the admin-sdk service account json created from firebase, auth and messaging will not be functional without it.


